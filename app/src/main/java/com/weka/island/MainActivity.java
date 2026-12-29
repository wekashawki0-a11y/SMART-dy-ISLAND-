package com.weka.island;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.provider.Settings;
import android.net.Uri;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.content.pm.ResolveInfo;
import android.content.pm.PackageManager;
import java.util.*;

public class MainActivity extends Activity {

    private LinearLayout list;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("DYNX_APPS", MODE_PRIVATE);
        showScreen();
    }

    private int dp(float n) {
        return (int)(n * getResources().getDisplayMetrics().density);
    }

    private void showScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(25), dp(20), dp(15));
        root.setBackgroundColor(Color.rgb(12,13,17));

        TextView title = new TextView(this);
        title.setText("DYNX");
        title.setTextColor(Color.WHITE);
        title.setTextSize(30);
        title.setGravity(Gravity.CENTER);
        title.setTypeface(null, 1);
        root.addView(title);

        TextView heading = new TextView(this);
        heading.setText("APP MANAGER");
        heading.setTextColor(Color.WHITE);
        heading.setTextSize(18);
        heading.setPadding(0, dp(24), 0, dp(5));
        heading.setTypeface(null, 1);
        root.addView(heading);

        TextView info = new TextView(this);
        info.setText("Choose which apps DYNX can monitor");
        info.setTextColor(Color.LTGRAY);
        info.setTextSize(13);
        root.addView(info);

        ScrollView scroll = new ScrollView(this);
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(0, dp(12), 0, dp(12));
        scroll.addView(list);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        Button settings = new Button(this);
        settings.setText("Island Settings");
        settings.setAllCaps(false);
        settings.setOnClickListener(v ->
            startActivity(new Intent(this, IslandSettingsActivity.class)));
        root.addView(settings);

        Button overlay = new Button(this);
        overlay.setText("Start DYNX Island");
        overlay.setAllCaps(false);
        overlay.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
                startActivity(i);
            } else {
                startService(new Intent(this, IslandOverlayService.class));
            }
        });
        root.addView(overlay);

        setContentView(root);
        loadApps();
    }

    private void loadApps() {
        list.removeAllViews();

        Intent intent = new Intent(Intent.ACTION_MAIN, null);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);

        PackageManager pm = getPackageManager();
        List<ResolveInfo> apps = pm.queryIntentActivities(intent, 0);

        Collections.sort(apps, (a,b) ->
            String.CASE_INSENSITIVE_ORDER.compare(
                a.loadLabel(pm).toString(), b.loadLabel(pm).toString()));

        for (ResolveInfo app : apps) {
            String packageName = app.activityInfo.packageName;
            if (packageName.equals(getPackageName())) continue;

            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(10), dp(9), dp(10), dp(9));

            ImageView icon = new ImageView(this);
            try {
                icon.setImageDrawable(app.loadIcon(pm));
            } catch (Exception ignored) {}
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
            line.setBackgroundColor(Color.rgb(45,46,52));
            list.addView(line, new LinearLayout.LayoutParams(-1, dp(1)));
        }
    }
}
