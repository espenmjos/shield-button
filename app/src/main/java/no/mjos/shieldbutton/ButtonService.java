package no.mjos.shieldbutton;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.util.Log;
import android.view.KeyEvent;
import android.view.accessibility.AccessibilityEvent;

public final class ButtonService extends AccessibilityService {
    static final String PREFS = "button_settings";
    static final String TARGET = "target_package";
    static final String DEFAULT_TARGET = "";
    private boolean consumeRelease;
    private SourceKeeper keeper;

    static Intent launchIntent(PackageManager pm, String target) {
        if (target == null || target.isEmpty()) return null;
        Intent intent = pm.getLeanbackLaunchIntentForPackage(target);
        return intent != null ? intent : pm.getLaunchIntentForPackage(target);
    }
    @Override public void onAccessibilityEvent(AccessibilityEvent event) { }
    @Override public void onInterrupt() { }
    @Override protected void onServiceConnected() {
        Log.i("ShieldButton", "Service connected");
        if (keeper != null) keeper.stop();
        keeper = new SourceKeeper(this);
        keeper.start();
    }
    @Override public void onDestroy() { if (keeper != null) keeper.stop(); super.onDestroy(); }
    @Override protected boolean onKeyEvent(KeyEvent event) {
        if (event.getKeyCode() != KeyEvent.KEYCODE_BUTTON_12) return false;
        if (event.getAction() == KeyEvent.ACTION_UP) {
            boolean consumed = consumeRelease;
            consumeRelease = false;
            return consumed;
        }
        if (event.getAction() != KeyEvent.ACTION_DOWN) return false;
        if (event.getRepeatCount() != 0) return consumeRelease;
        String target = getSharedPreferences(PREFS, MODE_PRIVATE).getString(TARGET, DEFAULT_TARGET);
        Intent intent = launchIntent(getPackageManager(), target);
        if (intent == null) return false;
        try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            consumeRelease = true;
            Log.i("ShieldButton", "Netflix button launched " + target);
            return true;
        } catch (RuntimeException e) {
            Log.w("ShieldButton", "Unable to launch selected app", e);
            return false;
        }
    }
}
