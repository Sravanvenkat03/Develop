package in.panta.sahayi;

import android.app.*;
import android.content.pm.PackageManager;
import android.location.*;
import android.os.*;
import android.speech.tts.TextToSpeech;
import android.text.InputType;
import android.view.*;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    // District headquarters, approximate coordinates.
    static final String[] NAMES = {"Alluri Sitharama Raju","Anakapalli","Anantapur","Annamayya","Bapatla","Chittoor","Dr. B.R. Ambedkar Konaseema","East Godavari","Eluru","Guntur","Kakinada","Krishna","Kurnool","Markapuram","Nandyal","NTR","Palnadu","Parvathipuram Manyam","Polavaram","Prakasam","SPSR Nellore","Sri Sathya Sai","Srikakulam","Tirupati","Visakhapatnam","Vizianagaram","West Godavari","YSR Kadapa"};
    static final float[][] LL = {{18.08f,82.67f},{17.69f,83.00f},{14.68f,77.60f},{14.05f,78.75f},{15.90f,80.47f},{13.22f,79.10f},{16.58f,82.01f},{17.00f,81.80f},{16.71f,81.10f},{16.31f,80.44f},{16.99f,82.25f},{16.19f,81.14f},{15.83f,78.04f},{15.74f,79.27f},{15.48f,78.48f},{16.51f,80.65f},{16.24f,80.05f},{18.78f,83.43f},{17.52f,81.78f},{15.51f,80.05f},{14.44f,79.99f},{14.17f,77.81f},{18.30f,83.90f},{13.63f,79.42f},{17.69f,83.22f},{18.11f,83.40f},{16.54f,81.52f},{14.47f,78.82f}};

    TextToSpeech tts;
    boolean ttsReady;
    boolean te;
    int tab;
    String loadError = "";

    String s(String en, String tel) { return te ? tel : en; }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        tts = new TextToSpeech(this, new TextToSpeech.OnInitListener() {
            public void onInit(int status) { ttsReady = status == TextToSpeech.SUCCESS; }
        });
        if (Build.VERSION.SDK_INT >= 33) requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
        Store.schedule(this);
    }

    @Override protected void onResume() { super.onResume(); show(); reload(); }
    @Override protected void onDestroy() { tts.shutdown(); super.onDestroy(); }

    void reload() {
        new Thread() { public void run() {
            final boolean ok = Store.refresh(MainActivity.this);
            Store.notifyDue(MainActivity.this);
            runOnUiThread(new Runnable() { public void run() {
                loadError = ok ? "" : s("Could not get weather. Check internet.", "వాతావరణం రాలేదు. ఇంటర్నెట్ చూడండి.");
                show();
            } });
        } }.start();
    }

    TextView text(LinearLayout box, String value, int size, int color) {
        TextView v = new TextView(this);
        v.setText(value); v.setTextSize(size); v.setTextColor(color); v.setPadding(8, 16, 8, 16);
        box.addView(v); return v;
    }
    Button button(LinearLayout box, String label, final Runnable action) {
        Button b = new Button(this);
        b.setText(label); b.setAllCaps(false); b.setTextSize(17);
        b.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { action.run(); } });
        box.addView(b); return b;
    }
    void speak(String words) {
        if (!ttsReady || tts.setLanguage(te ? new Locale("te", "IN") : new Locale("en", "IN")) < 0) {
            Toast.makeText(this, s("Voice not installed on this phone", "ఈ ఫోన్‌లో తెలుగు వాయిస్ లేదు. సెట్టింగ్స్‌లో ఇన్‌స్టాల్ చేయండి"), Toast.LENGTH_LONG).show();
            return;
        }
        tts.speak(words, TextToSpeech.QUEUE_FLUSH, null, "read");
    }

    void show() {
        te = Store.telugu(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 24, 24, 48);
        root.setFitsSystemWindows(true);
        text(root, s("Panta Sahayi - Maize", "పంట సహాయి - మొక్కజొన్న"), 24, 0xFF1B5E20);
        button(root, te ? "English" : "తెలుగు", new Runnable() { public void run() {
            Store.p(MainActivity.this).edit().putBoolean("te", !te).apply(); Store.schedule(MainActivity.this); show();
        } });
        button(root, tab == 0 ? s("Open crop guide", "పంట సమాచారం చూడండి") : s("Back to my crop", "నా పంటకు తిరిగి వెళ్ళండి"), new Runnable() { public void run() { tab = 1 - tab; show(); } });
        if (tab == 1) {
            button(root, s("🔊 Read aloud", "🔊 చదివి వినిపించు"), new Runnable() { public void run() { speak(Plan.guide(te)); } });
            text(root, Plan.guide(te), 18, 0xFF212121);
        } else home(root);
        ScrollView sc = new ScrollView(this);
        sc.addView(root);
        setContentView(sc);
    }

    void home(LinearLayout root) {
        final Forecast f = Store.cached(this);
        String place = Store.p(this).getString("place", "Guntur");
        text(root, "📍 " + (place.equals("gps") ? s("My field", "నా పొలం") : place), 18, 0xFF212121);
        text(root, f == null ? (loadError.length() > 0 ? loadError : s("Getting weather...", "వాతావరణం తెస్తోంది...")) : f.summary(te), 18, 0xFF0D47A1);
        if (f != null) text(root, "Weather data: Open-Meteo.com (CC BY 4.0)", 12, 0xFF757575);
        button(root, s("Choose district", "జిల్లా ఎంచుకోండి"), new Runnable() { public void run() {
            new AlertDialog.Builder(MainActivity.this).setItems(NAMES, new android.content.DialogInterface.OnClickListener() {
                public void onClick(android.content.DialogInterface d, int i) { setPlace(NAMES[i], LL[i][0], LL[i][1]); }
            }).show();
        } });
        button(root, s("Use my field location", "నా పొలం లొకేషన్ వాడు"), new Runnable() { public void run() { locate(); } });
        float acres = Store.p(this).getFloat("acres", 1f);
        button(root, s("Land: ", "విస్తీర్ణం: ") + acres + s(" acre", " ఎకరాలు"), new Runnable() { public void run() { askAcres(); } });
        final Calendar sow = Store.sowing(this);
        final SimpleDateFormat fmt = new SimpleDateFormat("d MMM yyyy", te ? new Locale("te", "IN") : Locale.ENGLISH);
        button(root, sow == null ? s("Set sowing date", "విత్తిన తేదీ పెట్టండి") : s("Sown: ", "విత్తిన తేదీ: ") + fmt.format(sow.getTime()), new Runnable() { public void run() {
            Calendar c = sow != null ? sow : Calendar.getInstance();
            new DatePickerDialog(MainActivity.this, new DatePickerDialog.OnDateSetListener() {
                public void onDateSet(DatePicker v, int y, int m, int d) {
                    Calendar k = Calendar.getInstance(); k.clear(); k.set(y, m, d, 0, 0);
                    Store.p(MainActivity.this).edit().putLong("sow", k.getTimeInMillis()).apply();
                    Store.schedule(MainActivity.this); Store.notifyDue(MainActivity.this); show();
                }
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
        } });
        if (sow == null) return;
        text(root, Store.season(this) == Plan.KHARIF ? s("Kharif plan", "ఖరీఫ్ ప్రణాళిక") : s("Rabi plan", "రబీ ప్రణాళిక"), 20, 0xFF1B5E20);
        text(root, s("Days are approximate. Check doses with your agriculture officer.", "రోజులు సుమారుగా మాత్రమే. ఎరువు, మందు మోతాదులను వ్యవసాయ అధికారితో నిర్ధారించుకోండి."), 15, 0xFFB71C1C);
        Calendar today = Calendar.getInstance(); today.set(Calendar.HOUR_OF_DAY, 0); today.set(Calendar.MINUTE, 0); today.set(Calendar.SECOND, 0); today.set(Calendar.MILLISECOND, 0);
        for (Plan.Task t : Store.tasks(this)) {
            Calendar d = Store.due(sow, t.day);
            boolean past = d.before(today);
            boolean soon = !past && d.getTimeInMillis() - today.getTimeInMillis() < 3 * 86400000L;
            final String words = soon ? Store.withRain(t, f, te) : t.text(te);
            TextView v = text(root, (past ? "✓ " : soon ? "👉 " : "") + fmt.format(d.getTime()) + s("  (day ", "  (రోజు ") + t.day + ")\n" + words + "  🔊", 17, past ? 0xFF9E9E9E : 0xFF212121);
            if (soon) v.setBackgroundColor(0xFFFFF9C4);
            v.setOnClickListener(new View.OnClickListener() { public void onClick(View x) { speak(words); } });
        }
    }

    void askAcres() {
        final EditText in = new EditText(this);
        in.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        new AlertDialog.Builder(this).setTitle(s("How many acres?", "ఎన్ని ఎకరాలు?")).setView(in)
            .setPositiveButton("OK", new android.content.DialogInterface.OnClickListener() {
                public void onClick(android.content.DialogInterface d, int w) {
                    try {
                        float a = Float.parseFloat(in.getText().toString());
                        if (a > 0 && a <= 100) { Store.p(MainActivity.this).edit().putFloat("acres", a).apply(); show(); }
                    } catch (NumberFormatException e) { /* keep old value */ }
                }
            }).show();
    }

    void setPlace(String name, float lat, float lon) {
        Store.p(this).edit().putString("place", name).putFloat("lat", lat).putFloat("lon", lon).remove("at").remove("sig").apply();
        show(); reload();
    }

    void locate() {
        if (checkSelfPermission("android.permission.ACCESS_COARSE_LOCATION") != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{"android.permission.ACCESS_COARSE_LOCATION"}, 2); return;
        }
        LocationManager lm = (LocationManager) getSystemService(LOCATION_SERVICE);
        try {
            Location l = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
            if (l != null) { use(l); return; }
            lm.requestSingleUpdate(LocationManager.NETWORK_PROVIDER, new LocationListener() {
                public void onLocationChanged(Location x) { use(x); }
                public void onStatusChanged(String a, int b, Bundle c) {}
                public void onProviderEnabled(String a) {}
                public void onProviderDisabled(String a) {}
            }, null);
            Toast.makeText(this, s("Finding location...", "లొకేషన్ వెతుకుతోంది..."), Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, s("Turn on location, or choose a district", "లొకేషన్ ఆన్ చేయండి, లేదా జిల్లా ఎంచుకోండి"), Toast.LENGTH_LONG).show();
        }
    }
    void use(Location l) {
        // Two decimals (about 1 km) is enough for weather.
        setPlace("gps", Math.round(l.getLatitude() * 100) / 100f, Math.round(l.getLongitude() * 100) / 100f);
    }

    @Override public void onRequestPermissionsResult(int code, String[] p, int[] r) {
        if (code == 2 && r.length > 0 && r[0] == PackageManager.PERMISSION_GRANTED) locate();
    }
}
