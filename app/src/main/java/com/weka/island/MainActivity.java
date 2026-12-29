package com.weka.island;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.provider.Settings;
import android.net.Uri;
import android.graphics.Color;
import android.view.View;
import android.widget.*;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.view.Gravity;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import java.util.*;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        findViewById(R.id.appearanceButton).setOnClickListener(v ->
            startActivity(new Intent(this, IslandSettingsActivity.class)));

        findViewById(R.id.islandToggle).setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
                startActivity(i);
                return;
            }

            boolean enabled = getPreferences(0).getBoolean("island_enabled", false);
            if (enabled) {
                stopService(new Intent(this, IslandOverlayService.class));
            } else {
                startService(new Intent(this, IslandOverlayService.class));
            }
            getPreferences(0).edit().putBoolean("island_enabled", !enabled).apply();
            updateToggle();
        });

        findViewById(R.id.testIsland).setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                Toast.makeText(this, "Allow Display over other apps first", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent i = new Intent(this, IslandOverlayService.class);
            i.setAction("com.weka.island.TEST_ISLAND");
            startService(i);
        });

        findViewById(R.id.appsButton).setOnClickListener(v -> showAppManager());
        findViewById(R.id.notificationsButton).setOnClickListener(v ->
            Toast.makeText(this, "Notification settings are coming next", Toast.LENGTH_SHORT).show());
        findViewById(R.id.appThemeButton).setOnClickListener(v ->
            Toast.makeText(this, "Appearance settings are coming next", Toast.LENGTH_SHORT).show());

        updateToggle();
    }

    private void updateToggle() {
        boolean enabled = getPreferences(0).getBoolean("island_enabled", false);
        Button button = findViewById(R.id.islandToggle);
        button.setText(enabled ? "TURN ISLAND OFF" : "TURN ISLAND ON");
    }

    private void showAppManager() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(20), dp(18), dp(12));
        root.setBackgroundColor(Color.rgb(11, 13, 18));

        TextView title = new TextView(this);
        title.setText("DYNX • APP MANAGER");
        title.setTextColor(Color.WHITE);
        title.setTextSize(22);
        title.setTypeface(null, Typeface.BOLD);
        root.addView(title);

        TextView info = new TextView(this);
        info.setText("Choose which apps can appear in your Dynamic Island.");
        info.setTextColor(Color.LTGRAY);
        info.setTextSize(13);
        root.addView(info);

        ScrollView scroll = new ScrollView(this);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        Button back = new Button(this);
        back.setText("BACK TO HOME");
        back.setOnClickListener(v -> {
            setContentView(R.layout.activity_main);
            recreate();
        });
        root.addView(back);

        setContentView(root);
        loadApps(list);
    }

    private void loadApps(LinearLayout list) {
        PackageManager pm = getPackageManager();
        Intent intent = new Intent(Intent.ACTION_MAIN, null);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> apps = pm.queryIntentActivities(intent, 0);

        Collections.sort(apps, (a, b) ->
            String.CASE_INSENSITIVE_ORDER.compare(
                a.loadLabel(pm).toString(), b.loadLabel(pm).toString()));

        android.content.SharedPreferences prefs =
            getSharedPreferences("DYNX_APPS", MODE_PRIVATE);

        for (ResolveInfo app : apps) {
            String packageName = app.activityInfo.packageName;
            if (packageName.equals(getPackageName())) continue;

            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(10), dp(9), dp(10), dp(9));

            ImageView icon = new ImageView(this);
            try { icon.setImageDrawable(app.loadIcon(pm)); }
            catch (Exception ignored) {}
            row.addView(icon, new LinearLayout.LayoutParams(dp(40), dp(40)));

            TextView name = new TextView(this);
            name.setText(app.loadLabel(pm));
            name.setTextColor(Color.WHITE);
            name.setTextSize(15);
            name.setPadding(dp(12), 0, dp(5), 0);
            row.addView(name, new LinearLayout.LayoutParams(0, -2, 1));

            Switch toggle = new Switch(this);
            toggle.setTextOn("ON");
            toggle.setTextOff("OFF");
            toggle.setChecked(prefs.getBoolean(packageName, false));
            toggle.setOnCheckedChangeListener((button, checked) ->
                prefs.edit().putBoolean(packageName, checked).apply());
            row.addView(toggle);

            list.addView(row);
            View line = new View(this);
            line.setBackgroundColor(Color.rgb(45, 46, 52));
            list.addView(line, new LinearLayout.LayoutParams(-1, dp(1)));
        }
    }

    private int dp(float n) {
        return (int) (n * getResources().getDisplayMetrics().density);
    }
}
