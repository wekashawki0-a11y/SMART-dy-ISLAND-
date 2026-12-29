package com.weka.island;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setBackgroundColor(Color.rgb(245, 245, 245));
        root.setPadding(24, 24, 24, 24);

        TextView title = new TextView(this);
        title.setText("WEKA ISLAND");
        title.setTextColor(Color.BLACK);
        title.setTextSize(28);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);

        TextView island = new TextView(this);
        island.setText("●     WEKA ISLAND     ●");
        island.setTextColor(Color.WHITE);
        island.setTextSize(17);
        island.setTypeface(null, Typeface.BOLD);
        island.setGravity(Gravity.CENTER);
        island.setBackgroundColor(Color.BLACK);
        island.setPadding(45, 22, 45, 22);

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, 70);
        params.topMargin = 35;

        root.addView(title);
        root.addView(island, params);

        setContentView(root);
    }
}
