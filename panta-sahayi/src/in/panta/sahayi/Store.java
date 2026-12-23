package in.panta.sahayi;

import android.app.*;
import android.app.job.*;
import android.content.*;
import org.json.*;
import java.io.*;
import java.net.*;
import java.util.*;

/** Saved settings, weather download, reminders and notifications. */
public class Store {
    static SharedPreferences p(Context c) { return c.getSharedPreferences("s", 0); }
    static boolean telugu(Context c) { return p(c).getBoolean("te", true); }

    static Calendar sowing(Context c) {
        long ms = p(c).getLong("sow", 0);
        if (ms == 0) return null;
        Calendar k = Calendar.getInstance(); k.setTimeInMillis(ms); return k;
    }
    static int season(Context c) {
        Calendar s = sowing(c);
        if (s == null) return Plan.KHARIF;
        int m = s.get(Calendar.MONTH);
        return (m >= Calendar.MAY && m <= Calendar.AUGUST) ? Plan.KHARIF : Plan.RABI;
    }
    static List<Plan.Task> tasks(Context c) { return Plan.tasks(season(c), p(c).getFloat("acres", 1f)); }

    static Calendar due(Calendar sow, int day) {
        Calendar d = (Calendar) sow.clone();
        d.add(Calendar.DAY_OF_MONTH, day);
        d.set(Calendar.HOUR_OF_DAY, 6); d.set(Calendar.MINUTE, 30); d.set(Calendar.SECOND, 0);
        return d;
    }

    static PendingIntent alarmIntent(Context c, int i) {
        return PendingIntent.getBroadcast(c, i, new Intent(c, Receiver.class).setAction("task"),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    static void schedule(Context c) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        for (int i = 0; i < 20; i++) am.cancel(alarmIntent(c, i));
        Calendar s = sowing(c);
        if (s != null) {
            List<Plan.Task> t = tasks(c);
            for (int i = 0; i < t.size(); i++) {
                long at = due(s, t.get(i).day).getTimeInMillis();
                if (at > System.currentTimeMillis()) am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, alarmIntent(c, i));
            }
        }
        JobScheduler js = (JobScheduler) c.getSystemService(Context.JOB_SCHEDULER_SERVICE);
        for (JobInfo j : js.getAllPendingJobs()) if (j.getId() == 1) return;
        js.schedule(new JobInfo.Builder(1, new ComponentName(c, WeatherJob.class))
                .setPeriodic(60 * 60 * 1000L).setPersisted(true)
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY).build());
    }

    /** Notify today's tasks once. */
    static synchronized void notifyDue(Context c) {
        Calendar s = sowing(c);
        if (s == null) return;
        Calendar now = Calendar.getInstance();
        Forecast f = cached(c);
        boolean te = telugu(c);
        List<Plan.Task> t = tasks(c);
        for (int i = 0; i < t.size(); i++) {
            Calendar d = due(s, t.get(i).day);
            String key = "done" + s.getTimeInMillis() + "_" + i;
            boolean today = d.get(Calendar.YEAR) == now.get(Calendar.YEAR) && d.get(Calendar.DAY_OF_YEAR) == now.get(Calendar.DAY_OF_YEAR);
            if (!today || now.before(d) || p(c).getBoolean(key, false)) continue;
            if (notify(c, 10 + i, te ? "మొక్కజొన్న: ఈ రోజు పని" : "Maize: today's work", withRain(t.get(i), f, te)))
                p(c).edit().putBoolean(key, true).apply();
        }
    }

    static String withRain(Plan.Task t, Forecast f, boolean te) {
        if (t.waitIfRain && f != null && f.holdFieldWork())
            return (te ? "⚠ వర్షం వచ్చే అవకాశం ఉంది. నీరు, ఎరువు, పిచికారీ వాయిదా వేయండి.\n" : "⚠ Rain is likely. Delay irrigation, fertilizer and spraying.\n") + t.text(te);
        return t.text(te);
    }

    /** Channels exist from Android 8; built by reflection because we compile against Android 6. */
    static boolean notify(Context c, int id, String title, String text) {
        try {
            NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
            Notification.Builder b = new Notification.Builder(c)
                    .setSmallIcon(R.drawable.icon).setContentTitle(title).setContentText(text)
                    .setStyle(new Notification.BigTextStyle().bigText(text)).setAutoCancel(true)
                    .setDefaults(Notification.DEFAULT_ALL)
                    .setContentIntent(PendingIntent.getActivity(c, 0, new Intent(c, MainActivity.class), PendingIntent.FLAG_IMMUTABLE));
            if (android.os.Build.VERSION.SDK_INT >= 26) {
                Class<?> ch = Class.forName("android.app.NotificationChannel");
                Object channel = ch.getConstructor(String.class, CharSequence.class, int.class).newInstance("farm", "Farm alerts", 4);
                NotificationManager.class.getMethod("createNotificationChannel", ch).invoke(nm, channel);
                Notification.Builder.class.getMethod("setChannelId", String.class).invoke(b, "farm");
                if (!(Boolean) NotificationManager.class.getMethod("areNotificationsEnabled").invoke(nm)) return false;
            }
            nm.notify(id, b.build());
            return true;
        } catch (Exception e) {
            android.util.Log.e("panta", "notify", e);
            return false;
        }
    }

    static double[] from(JSONArray a, int start) throws JSONException {
        double[] out = new double[Math.max(0, Math.min(48, a.length() - start))];
        for (int i = 0; i < out.length; i++) out[i] = a.optDouble(start + i, 0);
        return out;
    }

    static Forecast parse(String json) throws JSONException {
        JSONObject h = new JSONObject(json).getJSONObject("hourly");
        JSONArray time = h.getJSONArray("time");
        long now = System.currentTimeMillis() / 1000;
        int start = 0;
        while (start < time.length() - 1 && time.getLong(start + 1) <= now) start++;
        return Forecast.of(from(h.getJSONArray("precipitation"), start), from(h.getJSONArray("precipitation_probability"), start),
                from(h.getJSONArray("wind_gusts_10m"), start), from(h.getJSONArray("temperature_2m"), start));
    }

    /** Last downloaded forecast, only if under 6 hours old. */
    static Forecast cached(Context c) {
        if (System.currentTimeMillis() - p(c).getLong("at", 0) > 6 * 3600 * 1000L) return null;
        try { return parse(p(c).getString("json", "")); } catch (JSONException e) { return null; }
    }

    /** Network call; run off the main thread. */
    static boolean refresh(Context c) {
        float lat = p(c).getFloat("lat", 16.31f), lon = p(c).getFloat("lon", 80.44f);
        HttpURLConnection h = null;
        try {
            h = (HttpURLConnection) new URL("https://api.open-meteo.com/v1/forecast?latitude=" + lat + "&longitude=" + lon
                    + "&hourly=precipitation,precipitation_probability,wind_gusts_10m,temperature_2m&forecast_days=4&timeformat=unixtime&timezone=Asia%2FKolkata").openConnection();
            h.setConnectTimeout(15000); h.setReadTimeout(15000);
            BufferedReader r = new BufferedReader(new InputStreamReader(h.getInputStream(), "UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (String line; (line = r.readLine()) != null; ) sb.append(line);
            r.close();
            Forecast f = parse(sb.toString());
            synchronized (Store.class) {
                String msg = f.alert(p(c).getString("sig", null), telugu(c));
                SharedPreferences.Editor e = p(c).edit().putString("json", sb.toString()).putLong("at", System.currentTimeMillis());
                if (msg == null || notify(c, 1, telugu(c) ? "వాతావరణ హెచ్చరిక" : "Weather alert", msg)) e.putString("sig", f.signature());
                e.apply();
            }
            return true;
        } catch (Exception e) {
            android.util.Log.w("panta", "weather", e);
            return false;
        } finally {
            if (h != null) h.disconnect();
        }
    }
}
