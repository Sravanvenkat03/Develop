import in.panta.sahayi.*;
public class T {
    static void check(boolean ok, String what) { if (!ok) throw new AssertionError(what); }
    static double[] fill(double v) { double[] a = new double[48]; java.util.Arrays.fill(a, v); return a; }
    public static void main(String[] x) {
        for (int season = 0; season < 2; season++) {
            int last = -1;
            for (Plan.Task t : Plan.tasks(season, 1)) { check(t.day >= last, "order " + t.day); last = t.day; System.out.println(season + " day " + t.day + ": " + t.en); }
        }
        // nitrogen, P2O5, K2O supplied per acre
        check(Math.abs(52*.18 + (23+43+43)*.46 - 60) < 1.5 && Math.abs(52*.46-24) < 1 && Math.abs(33*.6-20) < 1, "kharif npk");
        check(Math.abs(70*.18 + (16+43*3)*.46 - 80) < 1.5 && Math.abs(70*.46-32) < 1 && Math.abs(53*.6-32) < 1, "rabi npk");
        Forecast dry = Forecast.of(fill(0), fill(10), fill(10), fill(30));
        Forecast wet = Forecast.of(fill(.5), fill(80), fill(10), fill(30));
        Forecast storm = Forecast.of(fill(2), fill(90), fill(55), fill(30));
        check(dry.alert(null, false) == null, "dry quiet");
        check(wet.alert(dry.signature(), false).startsWith("Rain possible"), "rain");
        check(wet.alert(wet.signature(), false) == null, "no repeat");
        check(storm.alert(wet.signature(), false).startsWith("Heavy rain"), "heavy");
        check(dry.alert(wet.signature(), false).startsWith("Rain is no longer"), "cleared");
        check(!dry.holdFieldWork() && wet.holdFieldWork(), "hold");
        System.out.println("ALL PASSED");
    }
}
