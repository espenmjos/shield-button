package no.mjos.shieldbutton;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.provider.Settings;
import android.util.Log;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.Locale;

/**
 * A television behind a soundbar can take the soundbar back while it starts, after the Shield has been chosen.
 * This watches the first minute after the Shield wakes. If the Shield has lost its place, HDMI-CEC is turned off and on,
 * which makes the Shield announce itself again. Needs two permissions that are given with adb.
 */
final class SourceKeeper {
    static final String ENABLED = "keep_source";
    private static final String UNFINISHED = "cec_off";
    private static final String CEC = "hdmi_control_enabled";
    private static final String TAG = "ShieldButton";
    /** Milliseconds after waking. */
    private static final long FIRST = 6_000, LAST = 60_000, STEP = 1_500;
    private final Context context;
    private final SharedPreferences prefs;
    private volatile int round;
    private final BroadcastReceiver screen = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent intent) {
            int mine = ++round;
            if (!Intent.ACTION_SCREEN_ON.equals(intent.getAction()) || !prefs.getBoolean(ENABLED, false) || !allowed(context)) return;
            Thread thread = new Thread(() -> watch(mine, System.currentTimeMillis()), "source-keeper");
            thread.setDaemon(true);
            thread.start();
        }
    };

    SourceKeeper(Context context) {
        this.context = context;
        prefs = context.getSharedPreferences(ButtonService.PREFS, Context.MODE_PRIVATE);
    }
    static boolean allowed(Context c) {
        return c.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) == PackageManager.PERMISSION_GRANTED
            && c.checkSelfPermission(Manifest.permission.READ_LOGS) == PackageManager.PERMISSION_GRANTED;
    }
    void start() {
        // If the app was stopped between off and on, CEC must not stay off.
        if (prefs.getBoolean(UNFINISHED, false) && allowed(context)) cec(true);
        IntentFilter filter = new IntentFilter(Intent.ACTION_SCREEN_ON);
        filter.addAction(Intent.ACTION_SCREEN_OFF);
        context.registerReceiver(screen, filter);
    }
    void stop() {
        round++;
        try { context.unregisterReceiver(screen); } catch (IllegalArgumentException ignored) { }
    }

    /** Decides when to act: lost for a while and not just in passing, twice at the most, and with a pause between. */
    static final class Judge {
        private long lostSince = -1, quietUntil = 0;
        private int done = 0;
        /** [active] is null when nothing is known. */
        boolean act(long time, Boolean active) {
            if (active == null || active) { lostSince = -1; return false; }
            if (time < quietUntil || done >= 2) return false;
            if (lostSince < 0) lostSince = time;
            if (time - lostSince < 3_000) return false;
            done++;
            lostSince = -1;
            quietUntil = time + 10_000;
            return true;
        }
    }
    /** What a line in the system log says about the Shield being the chosen source, or null. */
    static Boolean active(String line) {
        int at = line.indexOf("setIsActiveSource ");
        if (at < 0) return null;
        String value = line.substring(at + 18).trim();
        return value.startsWith("true") ? Boolean.TRUE : value.startsWith("false") ? Boolean.FALSE : null;
    }

    private void watch(int mine, long woke) {
        try {
            if (Settings.Global.getInt(context.getContentResolver(), CEC, 1) != 1) return;
            Judge judge = new Judge();
            Thread.sleep(FIRST);
            for (long time = FIRST; time < LAST && mine == round; time = System.currentTimeMillis() - woke) {
                if (judge.act(time, last(woke))) {
                    Log.i(TAG, "Source lost " + time / 1000 + " s after waking, announcing again");
                    cec(false);
                    try { Thread.sleep(1_500); } finally { cec(true); }
                }
                Thread.sleep(STEP);
            }
        } catch (InterruptedException ignored) {
        } catch (Exception e) {
            Log.w(TAG, "Unable to keep the source", e);
        }
    }
    private void cec(boolean on) {
        if (!on) prefs.edit().putBoolean(UNFINISHED, true).commit();
        Settings.Global.putInt(context.getContentResolver(), CEC, on ? 1 : 0);
        if (on) prefs.edit().putBoolean(UNFINISHED, false).commit();
    }
    private static Boolean last(long since) throws Exception {
        Process p = new ProcessBuilder("logcat", "-d", "-T", String.format(Locale.ROOT, "%.3f", since / 1000.0), "-s", "HdmiCecLocalDevicePlayback").redirectErrorStream(true).start();
        Boolean found = null;
        try (BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
            for (String line; (line = r.readLine()) != null; ) { Boolean now = active(line); if (now != null) found = now; }
        } finally { p.destroy(); }
        return found;
    }
}
