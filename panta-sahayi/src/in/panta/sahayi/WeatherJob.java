package in.panta.sahayi;

import android.app.job.*;

public class WeatherJob extends JobService {
    @Override public boolean onStartJob(final JobParameters params) {
        new Thread() { public void run() {
            Store.refresh(WeatherJob.this);
            Store.notifyDue(WeatherJob.this);
            jobFinished(params, false);
        } }.start();
        return true;
    }
    @Override public boolean onStopJob(JobParameters params) { return true; }
}
