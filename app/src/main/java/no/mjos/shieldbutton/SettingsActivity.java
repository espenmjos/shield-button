package no.mjos.shieldbutton;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class SettingsActivity extends Activity {
    private LinearLayout content;
    private SharedPreferences prefs;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences(ButtonService.PREFS, MODE_PRIVATE);
        showSettings();
    }
    private TextView text(String value, int size) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setPadding(12, 10, 12, 10);
        return view;
    }
    private Button button(String title, Runnable action) {
        Button view = new Button(this);
        view.setText(title);
        view.setAllCaps(false);
        view.setOnClickListener(v -> action.run());
        content.addView(view, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return view;
    }
    private void reset(String title) {
        ScrollView scroll = new ScrollView(this);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (32 * getResources().getDisplayMetrics().density);
        content.setPadding(pad, pad, pad, pad);
        content.setGravity(Gravity.CENTER_HORIZONTAL);
        scroll.addView(content);
        setContentView(scroll);
        content.addView(text(title, 26));
    }
    private String selectedLabel() {
        String pkg = prefs.getString(ButtonService.TARGET, ButtonService.DEFAULT_TARGET);
        if (pkg == null || pkg.isEmpty()) return "Not assigned";
        try { return getPackageManager().getApplicationLabel(getPackageManager().getApplicationInfo(pkg, 0)).toString(); }
        catch (PackageManager.NameNotFoundException e) { return "Not assigned (choose an app)"; }
    }
    private void showSettings() {
        reset("Shield Button");
        content.addView(text("Netflix button opens: " + selectedLabel(), 19));
        Button choose = button("Choose an app", this::showApps);
        button("Open accessibility settings", () -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        content.addView(text("Enable Shield Button in accessibility settings. Then press the Netflix button to open your chosen app.", 16));
        boolean keep = prefs.getBoolean(SourceKeeper.ENABLED, false);
        button("Keep the soundbar on the Shield: " + (keep ? "On" : "Off"), () -> { prefs.edit().putBoolean(SourceKeeper.ENABLED, !keep).apply(); showSettings(); });
        content.addView(text(keep && !SourceKeeper.allowed(this) ? "This needs two permissions that are given with adb. See the README." : "For a TV that switches the soundbar to its own sound when it starts.", 16));
        choose.requestFocus();
    }
    private void addApps(Map<String, ResolveInfo> apps, String category) {
        Intent intent = new Intent(Intent.ACTION_MAIN).addCategory(category);
        for (ResolveInfo info : getPackageManager().queryIntentActivities(intent, 0)) {
            String pkg = info.activityInfo.packageName;
            if (!pkg.equals(getPackageName()) && ButtonService.launchIntent(getPackageManager(), pkg) != null) apps.put(pkg, info);
        }
    }
    private void showApps() {
        reset("Choose an app");
        Map<String, ResolveInfo> apps = new HashMap<>();
        addApps(apps, Intent.CATEGORY_LAUNCHER);
        addApps(apps, Intent.CATEGORY_LEANBACK_LAUNCHER);
        List<ResolveInfo> sorted = new ArrayList<>(apps.values());
        Collections.sort(sorted, (a, b) -> String.CASE_INSENSITIVE_ORDER.compare(a.loadLabel(getPackageManager()).toString(), b.loadLabel(getPackageManager()).toString()));
        Button first = button("Use original Netflix button", () -> { prefs.edit().putString(ButtonService.TARGET, "").apply(); showSettings(); });
        for (ResolveInfo app : sorted) {
            String pkg = app.activityInfo.packageName;
            String label = app.loadLabel(getPackageManager()).toString();
            button(label, () -> { prefs.edit().putString(ButtonService.TARGET, pkg).apply(); showSettings(); });
        }
        first.requestFocus();
    }
}
