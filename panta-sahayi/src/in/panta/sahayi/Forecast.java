package in.panta.sahayi;

/** Decides what an hourly forecast means for a farmer. Arrays start at the current hour. */
public class Forecast {
    public double rain24, rain48, maxProb, maxGust, maxTemp;

    public static Forecast of(double[] rain, double[] prob, double[] gust, double[] temp) {
        Forecast f = new Forecast();
        f.maxTemp = -99;
        for (int i = 0; i < rain.length && i < 48; i++) {
            f.rain48 += rain[i];
            if (i >= 24) continue;
            f.rain24 += rain[i];
            f.maxProb = Math.max(f.maxProb, prob[i]);
            f.maxGust = Math.max(f.maxGust, gust[i]);
            f.maxTemp = Math.max(f.maxTemp, temp[i]);
        }
        return f;
    }

    public int rainLevel() {
        if (rain24 >= 35) return 2;
        return (rain24 >= 2 || maxProb >= 60) ? 1 : 0;
    }
    public boolean holdFieldWork() { return rain48 >= 10; }

    /** Changes only when something a farmer cares about changes. */
    public String signature() {
        return rainLevel() + "," + (maxGust >= 40 ? 1 : 0) + "," + (maxTemp >= 40 ? 1 : 0);
    }

    /** Alert to send given the last signature, or null if nothing worth telling. */
    public String alert(String last, boolean te) {
        String[] o = (last == null ? "0,0,0" : last).split(",");
        int oldRain = Integer.parseInt(o[0]);
        StringBuilder s = new StringBuilder();
        int r = rainLevel();
        long mm = Math.round(rain24), p = Math.round(maxProb);
        if (r > oldRain && r == 2) s.append(te ? "భారీ వర్షం అవకాశం: 24 గంటల్లో సుమారు " + mm + " మి.మీ. పొలంలో నీరు పోయేలా చూడండి. " : "Heavy rain likely: about " + mm + " mm in 24 hours. Open drainage channels. ");
        else if (r > oldRain) s.append(te ? "24 గంటల్లో వర్షం అవకాశం (" + p + "%, సుమారు " + mm + " మి.మీ). " : "Rain possible in 24 hours (" + p + "%, about " + mm + " mm). ");
        else if (r == 0 && oldRain > 0) s.append(te ? "వర్షం అవకాశం తగ్గింది. " : "Rain is no longer expected. ");
        if (maxGust >= 40 && !o[1].equals("1")) s.append(te ? "బలమైన గాలులు. పిచికారీ చేయవద్దు. " : "Strong wind expected. Do not spray. ");
        if (maxTemp >= 40 && !o[2].equals("1")) s.append(te ? "తీవ్రమైన ఎండ. పంటకు తేమ చూడండి. " : "Very hot day expected. Check soil moisture. ");
        return s.length() == 0 ? null : s.toString().trim();
    }

    public String summary(boolean te) {
        return te ? "వచ్చే 24 గంటలు: వర్షం " + Math.round(rain24) + " మి.మీ (" + Math.round(maxProb) + "%), గరిష్ఠ ఉష్ణోగ్రత " + Math.round(maxTemp) + "°C, గాలి " + Math.round(maxGust) + " కి.మీ/గం"
                  : "Next 24 hours: rain " + Math.round(rain24) + " mm (" + Math.round(maxProb) + "%), high " + Math.round(maxTemp) + "°C, wind gusts " + Math.round(maxGust) + " km/h";
    }
}
