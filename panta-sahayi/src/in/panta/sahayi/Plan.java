package in.panta.sahayi;

import java.util.ArrayList;
import java.util.List;

/** Maize calendar. Doses are kg per acre, computed from ICAR-IIMR Andhra Pradesh NPK figures. */
public class Plan {
    public static final int KHARIF = 0, RABI = 1;

    public static class Task {
        public final int day;
        public final String en, te;
        public final boolean waitIfRain;
        Task(int day, boolean waitIfRain, String en, String te) {
            this.day = day; this.waitIfRain = waitIfRain; this.en = en; this.te = te;
        }
        public String text(boolean telugu) { return telugu ? te : en; }
    }

    static String kg(double perAcre, double acres) { return String.valueOf(Math.round(perAcre * acres)); }

    public static List<Task> tasks(int season, double a) {
        List<Task> t = new ArrayList<Task>();
        boolean k = season == KHARIF;
        String dap = kg(k ? 52 : 70, a), mop = kg(k ? 33 : 53, a), u0 = kg(k ? 23 : 16, a), u = kg(43, a);
        t.add(new Task(0, false,
            "Sowing day. Basal fertilizer: DAP " + dap + " kg, potash (MOP) " + mop + " kg, urea " + u0 + " kg. Keep fertilizer 5 cm away from the seed. Water if the soil is dry.",
            "విత్తే రోజు. ఆఖరి దుక్కిలో ఎరువులు: డిఎపి " + dap + " కిలోలు, పొటాష్ (MOP) " + mop + " కిలోలు, యూరియా " + u0 + " కిలోలు. ఎరువు విత్తనానికి 5 సెం.మీ దూరంలో ఉండాలి. నేల పొడిగా ఉంటే నీరు పెట్టండి."));
        t.add(new Task(1, true,
            "Weed control before weeds come up (within 2 days of sowing): atrazine 50% WP " + kg(800, a) + " grams in " + kg(200, a) + " litres of water, on moist soil. Not if you grow an intercrop.",
            "కలుపు మొలవక ముందే (విత్తిన 2 రోజుల్లో): అట్రజిన్ 50% WP " + kg(800, a) + " గ్రాములు " + kg(200, a) + " లీటర్ల నీటిలో కలిపి తడి నేలపై పిచికారీ చేయండి. అంతర పంట ఉంటే వాడవద్దు."));
        t.add(new Task(7, false,
            "Check germination and fill gaps. Keep the soil moist, but do not let water stand.",
            "మొలకలు పరిశీలించి, ఖాళీలు పూరించండి. నేలలో తేమ ఉంచండి, నీరు నిల్వ ఉండకూడదు."));
        t.add(new Task(15, false,
            "First weeding. Check leaf whorls for fall armyworm (holes, sawdust-like droppings). If you see it, spray neem oil and contact your Rythu Seva Kendra.",
            "మొదటి కలుపు తీత. కత్తెర పురుగు కోసం ఆకు సుడులను చూడండి (రంధ్రాలు, రంపపు పొట్టు లాంటి విసర్జన). కనిపిస్తే వేప నూనె పిచికారీ చేసి రైతు సేవా కేంద్రాన్ని సంప్రదించండి."));
        if (!k) t.add(new Task(30, true, "Irrigate the field.", "పొలానికి నీరు పెట్టండి."));
        t.add(new Task(k ? 28 : 32, true,
            "Knee-high stage: second weeding, then top dress urea " + u + " kg on moist soil.",
            "మోకాలి ఎత్తు దశ: రెండవ కలుపు తీత, తరువాత తడి నేలలో యూరియా " + u + " కిలోలు వేయండి."));
        t.add(new Task(k ? 40 : 45, false,
            "Check for fall armyworm and stem borer. If many plants are damaged, ask the agriculture officer which spray to use.",
            "కత్తెర పురుగు, కాండం తొలిచే పురుగు కోసం చూడండి. ఎక్కువ మొక్కలు దెబ్బతింటే ఏ మందు వాడాలో వ్యవసాయ అధికారిని అడగండి."));
        t.add(new Task(k ? 48 : 57, true,
            "Before tasseling: top dress urea " + u + " kg. The crop must not go dry now.",
            "పూత (టాసెల్) రాకముందు: యూరియా " + u + " కిలోలు వేయండి. ఇప్పుడు పంట బెట్టకు గురికాకూడదు."));
        t.add(new Task(k ? 58 : 70, true,
            "Silking stage: water is very important. Irrigate if the soil is dry.",
            "పీచు (సిల్కింగ్) దశ: నీరు చాలా ముఖ్యం. నేల పొడిగా ఉంటే నీరు పెట్టండి."));
        if (!k) t.add(new Task(80, true,
            "Grain filling: top dress urea " + u + " kg and irrigate.",
            "గింజ పాలు పోసుకునే దశ: యూరియా " + u + " కిలోలు వేసి నీరు పెట్టండి."));
        t.add(new Task(k ? 75 : 95, true,
            "Grain filling: keep the soil moist.",
            "గింజ నిండే దశ: నేలలో తేమ ఉంచండి."));
        t.add(new Task(k ? 100 : 115, false,
            "Check for harvest: harvest when the husks are dry and brown. Dry the grain below 14% moisture before storing.",
            "కోతకు పరిశీలించండి: కండెలపై పొరలు ఎండి గోధుమ రంగులోకి వచ్చాక కోయండి. నిల్వకు ముందు గింజల తేమ 14% కంటే తక్కువకు ఆరబెట్టండి."));
        return t;
    }

    public static String guide(boolean te) {
        if (te) return "భూమి తయారీ\n2-3 సార్లు దున్ని చదును చేయండి. ఎకరాకు సుమారు 4 టన్నుల పశువుల ఎరువు వేయండి. బోదెలు, కాలువలు చేయండి. నీరు నిలవని నేల మేలు.\n\n"
            + "విత్తే సమయం\nఖరీఫ్: జూన్ 15 - జూలై 15. రబీ: అక్టోబర్ 15 - నవంబర్ 15 (రాయలసీమ), కోస్తాలో జనవరి మొదటి వారం వరకు.\n\n"
            + "విత్తనం\nఎకరాకు 7-8 కిలోల హైబ్రిడ్ విత్తనం. వరుసల మధ్య 60 సెం.మీ, మొక్కల మధ్య 20 సెం.మీ. 4-5 సెం.మీ లోతు.\n\n"
            + "ఎరువులు (ఎకరాకు పోషకాలు: నత్రజని-భాస్వరం-పొటాష్)\nఖరీఫ్ 60-24-20 కిలోలు, రబీ 80-32-32 కిలోలు. భూసార పరీక్ష ఫలితం ఉంటే దానిని అనుసరించండి. జింక్ లోపం ఉంటే మాత్రమే జింక్ సల్ఫేట్ 20 కిలోలు.\n\n"
            + "నీరు\nమొలక, పూతకు ముందు, పీచు, గింజ నిండే దశల్లో తప్పనిసరి.\n\n"
            + "కలుపు, పురుగులు\nవిత్తిన 15-45 రోజులు కలుపు లేకుండా చూడండి. కత్తెర పురుగును వారానికొకసారి పరిశీలించండి.";
        return "Land preparation\nPlough 2-3 times and level. Add about 4 tonnes of farmyard manure per acre. Make ridges and furrows. Well-drained soil is best.\n\n"
            + "Sowing time\nKharif: 15 June - 15 July. Rabi: 15 October - 15 November (Rayalaseema), up to the first week of January in coastal districts.\n\n"
            + "Seed\n7-8 kg hybrid seed per acre. 60 cm between rows, 20 cm between plants, 4-5 cm deep.\n\n"
            + "Fertilizer (nutrients per acre, N-P2O5-K2O)\nKharif 60-24-20 kg, rabi 80-32-32 kg. Follow your soil test if you have one. Zinc sulphate 20 kg only if the soil lacks zinc.\n\n"
            + "Water\nEssential at germination, before tasseling, at silking and at grain filling.\n\n"
            + "Weeds and pests\nKeep the field weed-free from day 15 to 45. Check for fall armyworm every week.";
    }
}
