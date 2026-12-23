package in.panta.sahayi;

import android.content.*;

public class Receiver extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent i) {
        if (!"task".equals(i.getAction())) Store.schedule(c);
        Store.notifyDue(c);
    }
}
