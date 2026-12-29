package com.weka.island;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.content.SharedPreferences;

public class IslandSettingsActivity extends Activity {

    private SharedPreferences prefs;
    private LinearLayout root;
    private TextView preview;
    private int width, height, radius, positionX, positionY, duration;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences("DYNX_SETTINGS", MODE_PRIVATE);

        width = prefs.getInt("island_width", 145);
        height = prefs.getInt("island_height", 42);
        radius = prefs.getInt("island_radius", 30);
        positionX = prefs.getInt("island_x", 0);
        positionY = prefs.getInt("island_y", 8);
        duration = prefs.getInt("island_duration", 4);

        buildScreen();
    }

    private int dp(int value) {
        return (int)(value * getResources().getDisplayMetrics().density);
    }

    private void buildScreen() {
        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(24), dp(20), dp(30));
        root.setBackgroundColor(Color.rgb(12,13,17));
        scroll.addView(root);

        TextView title = text("ISLAND SETTINGS", 24, Color.WHITE);
        title.setTypeface(null, 1);
        root.addView(title);

        TextView subtitle = text("Customize your DYNX experience", 13, Color.LTGRAY);
        root.addView(subtitle);

        preview = text("DYNX", 15, Color.WHITE);
        preview.setGravity(Gravity.CENTER);
        preview.setTypeface(null, 1);
        preview.setBackground(background());
        LinearLayout.LayoutParams previewParams =
            new LinearLayout.LayoutParams(dp(width), dp(height));
        previewParams.gravity = Gravity.CENTER;
        previewParams.topMargin = dp(28);
        previewParams.bottomMargin = dp(28);
        root.addView(preview, previewParams);

        addHeading("ISLAND MODE");

        RadioGroup modes = new RadioGroup(this);
        modes.setOrientation(RadioGroup.VERTICAL);

        String[] labels = {
            "Pop-up",
            "Dynamic",
            "Persistent Dynamic"
        };

        String[] values = {
            "popup",
            "dynamic",
            "persistent"
        };

        String current = prefs.getString("island_mode", "dynamic");

        for (int i = 0; i < labels.length; i++) {
            RadioButton radio = new RadioButton(this);
            radio.setText(labels[i]);
            radio.setTextColor(Color.WHITE);
            radio.setTag(values[i]);
            modes.addView(radio);
            if (current.equals(values[i])) radio.setChecked(true);
        }

        modes.setOnCheckedChangeListener((group, checkedId) -> {
            RadioButton selected = findViewById(checkedId);
            if (selected != null) {
                prefs.edit().putString(
                    "island_mode", selected.getTag().toString()
                ).apply();
            }
        });

        root.addView(modes);

        addHeading("SIZE & SHAPE");
        addSlider("Width", 100, 300, width, v -> width = v);
        addSlider("Height", 30, 100, height, v -> height = v);
        addSlider("Corner Radius", 5, 60, radius, v -> radius = v);

        addHeading("POSITION");
        addSlider("Horizontal Position", -150, 150, positionX,
            v -> positionX = v);
        addSlider("Vertical Position", 0, 120, positionY,
            v -> positionY = v);

        addHeading("DISPLAY TIME");
        addSlider("Duration (seconds)", 1, 15, duration,
            v -> duration = v);

        Button save = new Button(this);
        save.setText("Save Settings");
        save.setAllCaps(false);
        save.setOnClickListener(v -> {
            prefs.edit()
                .putInt("island_width", width)
                .putInt("island_height", height)
                .putInt("island_radius", radius)
                .putInt("island_x", positionX)
                .putInt("island_y", positionY)
                .putInt("island_duration", duration)
                .apply();

            if (android.provider.Settings.canDrawOverlays(this)) {
                startService(new android.content.Intent(
                    this, IslandOverlayService.class
                ));
            }

            Toast.makeText(this, "Settings saved", Toast.LENGTH_SHORT).show();
            updatePreview();
        });

        root.addView(save);
        setContentView(scroll);
    }

    private TextView text(String value, int size, int color) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        return view;
    }

    private void addHeading(String value) {
        TextView heading = text(value, 16, Color.WHITE);
        heading.setTypeface(null, 1);
        heading.setPadding(0, dp(24), 0, dp(8));
        root.addView(heading);
    }

    private void addSlider(String label, int min, int max,
                           int initial, OnValueChanged callback) {
        TextView name = text(label, 13, Color.LTGRAY);
        root.addView(name);

        SeekBar seek = new SeekBar(this);
        seek.setMax(max - min);
        seek.setProgress(Math.max(0, Math.min(max - min, initial - min)));

        TextView value = text(String.valueOf(initial), 12, Color.WHITE);
        root.addView(value);
        root.addView(seek);

        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar bar, int progress,
                                          boolean fromUser) {
                int result = min + progress;
                value.setText(String.valueOf(result));
                callback.changed(result);
                updatePreview();
                applyLiveSettings();
            }

            public void onStartTrackingTouch(SeekBar bar) {}
            public void onStopTrackingTouch(SeekBar bar) {}
        });
    }


    private void applyLiveSettings() {
        prefs.edit()
            .putInt("island_width", width)
            .putInt("island_height", height)
            .putInt("island_radius", radius)
            .putInt("island_x", positionX)
            .putInt("island_y", positionY)
            .putInt("island_duration", duration)
            .apply();

        if (android.provider.Settings.canDrawOverlays(this)) {
            startService(new android.content.Intent(
                this, IslandOverlayService.class
            ));
        }
    }

    private interface OnValueChanged {
        void changed(int value);
    }

    private GradientDrawable background() {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(Color.BLACK);
        shape.setCornerRadius(dp(radius));
        return shape;
    }

    private void updatePreview() {
        if (preview == null) return;
        preview.setBackground(background());
        preview.getLayoutParams().width = dp(width);
        preview.getLayoutParams().height = dp(height);
        preview.requestLayout();
    }
}
