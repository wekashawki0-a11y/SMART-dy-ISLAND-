package com.weka.island;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;

public class IslandAccessibilityService extends AccessibilityService {

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null) return;

        if (event.getEventType() == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            CharSequence name = event.getPackageName();
            if (name != null) {
                getSharedPreferences("WEKA_ISLAND", MODE_PRIVATE)
                    .edit()
                    .putString("current_app", name.toString())
                    .apply();
            }
        }
    }

    @Override
    public void onInterrupt() {
    }
}
