package in.panta.sahayi;
public class P {
    public static void main(String[] x) throws Exception {
        long h = System.currentTimeMillis() / 3600000 * 3600;
        StringBuilder t = new StringBuilder(), r = new StringBuilder(), o = new StringBuilder();
        for (int i = -5; i < 91; i++) { String c = i < 90 ? "," : ""; t.append(h + i * 3600).append(c); r.append(i < 0 ? 100 : i == 3 ? 12 : 0).append(c); o.append(20).append(c); }
        Forecast f = Store.parse("{\"hourly\":{\"time\":[" + t + "],\"precipitation\":[" + r + "],\"precipitation_probability\":[" + o + "],\"wind_gusts_10m\":[" + o + "],\"temperature_2m\":[" + o + "]}}");
        if (Math.round(f.rain24) != 12 || !f.holdFieldWork()) throw new AssertionError("parse " + f.rain24);
        System.out.println("PARSE OK: past hours ignored");
    }
}
