package com.weka.island;

import android.app.Service;
import android.content.Intent;
import android.content.BroadcastReceiver;
import android.content.IntentFilter;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.view.Gravity;
import android.view.WindowManager;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.TextView;
import android.animation.ValueAnimator;

public class IslandOverlayService extends Service {

    private WindowManager wm;
    private TextView island;
    private WindowManager.LayoutParams params;
    private Handler handler = new Handler();
    private BroadcastReceiver receiver;
    private boolean added = false;
    private android.app.PendingIntent notificationIntent;
    private String notificationPackage;
    private int compactWidth, compactHeight, expandedWidth, expandedHeight;
    private Runnable hideTask;
    private ValueAnimator sizeAnimator;

    @Override
    public void onCreate() {
        super.onCreate();

        wm = (WindowManager) getSystemService(WINDOW_SERVICE);

        island = new TextView(this);
        island.setText("");
        island.setTextColor(Color.WHITE);
        island.setTextSize(13);
        island.setTypeface(Typeface.DEFAULT_BOLD);
        island.setGravity(Gravity.CENTER);
        island.setMaxLines(2);
        island.setOnClickListener(v -> openNotificationTarget());
        island.setPadding(dp(14), dp(5), dp(14), dp(5));

        params = new WindowManager.LayoutParams(
            dp(145), dp(42),
            Build.VERSION.SDK_INT >= 26
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        );

        params.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;

        try {
            wm.addView(island, params);
            added = true;
            applySettings();
            registerUpdates();
        } catch (Exception e) {
            stopSelf();
        }
    }

    private void registerUpdates() {
        receiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if (!"com.weka.island.NOTIFICATION_UPDATE".equals(intent.getAction())) return;

                notificationPackage = intent.getStringExtra("package");
                notificationIntent = intent.getParcelableExtra("content_intent");

                String title = intent.getStringExtra("title");
                String message = intent.getStringExtra("message");

                if (title == null) title = "";
                if (message == null) message = "";

                String content = title;
                if (!message.isEmpty()) content += "\n" + message;
                if (content.trim().isEmpty()) content = "New notification";

                showNotification(content);
            }
        };

        IntentFilter filter = new IntentFilter("com.weka.island.NOTIFICATION_UPDATE");

        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(receiver, filter);
        }
    }


    private void openNotificationTarget() {
        try {
            if (notificationIntent != null) {
                notificationIntent.send();
                return;
            }

            if (notificationPackage != null) {
                Intent launch = getPackageManager()
                    .getLaunchIntentForPackage(notificationPackage);
                if (launch != null) {
                    launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(launch);
                }
            }
        } catch (android.app.PendingIntent.CanceledException ignored) {
        } catch (Exception ignored) {
        }
    }

    private void showNotification(String content) {
        if (!added || island == null) return;

        SharedPreferences prefs =
            getSharedPreferences("DYNX_SETTINGS", MODE_PRIVATE);

        String mode = prefs.getString("island_mode", "dynamic");
        int duration = prefs.getInt("island_duration", 4);

        if (hideTask != null) {
            handler.removeCallbacks(hideTask);
        }

        island.animate().cancel();
        island.setAlpha(0f);
        island.setScaleX(0.88f);
        island.setScaleY(0.88f);
        island.setText(content);
        island.setTextSize(12);
        island.setVisibility(View.VISIBLE);

        animateSize(expandedWidth, expandedHeight);

        ValueAnimator entrance = ValueAnimator.ofFloat(0f, 1f, 0.72f, 1f);
        entrance.setDuration(getAnimationDuration());
        entrance.setInterpolator(
            new android.view.animation.DecelerateInterpolator()
        );

        entrance.addUpdateListener(animation -> {
            if (island == null) return;
            float value = (float) animation.getAnimatedValue();
            island.setAlpha(value);
            float scale = 0.88f + (0.12f * value);
            island.setScaleX(scale);
            island.setScaleY(scale);
        });

        entrance.start();

        hideTask = () -> {
            animateSize(compactWidth, compactHeight);

            if ("persistent".equals(mode)) {
                island.animate()
                    .alpha(1f)
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(getAnimationDuration())
                    .start();

                handler.postDelayed(() -> {
                    island.setText("");
                    island.setTextSize(13);
                }, 400);
            } else {
                island.animate()
                    .alpha(0f)
                    .scaleX(0.88f)
                    .scaleY(0.88f)
                    .setDuration(getAnimationDuration())
                    .withEndAction(() -> {
                        island.setVisibility(View.GONE);
                        island.setAlpha(1f);
                        island.setScaleX(1f);
                        island.setScaleY(1f);
                    })
                    .start();
            }
        };

        handler.postDelayed(hideTask, duration * 1000L);
    }

    private long getAnimationDuration() {
        int speed = getSharedPreferences("DYNX_SETTINGS", MODE_PRIVATE)
            .getInt("animation_speed", 650);
        return Math.max(120, Math.min(1400, speed));
    }

    private void animateSize(int targetWidth, int targetHeight) {
        if (!added || params == null || island == null) return;
        if (sizeAnimator != null) sizeAnimator.cancel();
        int startWidth = params.width;
        int startHeight = params.height;
        sizeAnimator = ValueAnimator.ofFloat(0f, 1f);
        sizeAnimator.setDuration(getAnimationDuration());
        sizeAnimator.setInterpolator(new android.view.animation.PathInterpolator(0.22f, 1f, 0.36f, 1f));
        sizeAnimator.addUpdateListener(animation -> {
            float f = (float) animation.getAnimatedValue();
            params.width = startWidth + Math.round((targetWidth - startWidth) * f);
            params.height = startHeight + Math.round((targetHeight - startHeight) * f);
            try { wm.updateViewLayout(island, params); } catch (Exception ignored) {}
        });
        sizeAnimator.start();
    }

    private void applySettings() {
        if (!added) return;

        SharedPreferences prefs = getSharedPreferences("DYNX_SETTINGS", MODE_PRIVATE);

        compactWidth = dp(prefs.getInt("island_width", 145));
        compactHeight = dp(prefs.getInt("island_height", 42));
        int radius = prefs.getInt("island_radius", 30);
        int x = prefs.getInt("island_x", 0);
        int y = prefs.getInt("island_y", 8);

        expandedWidth = Math.min(dp(320),
            getResources().getDisplayMetrics().widthPixels - dp(32));
        expandedHeight = dp(76);

        params.width = compactWidth;
        params.height = compactHeight;
        params.x = dp(x);
        params.y = dp(y);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.BLACK);
        bg.setCornerRadius(dp(radius));
        island.setBackground(bg);

        String mode = prefs.getString("island_mode", "dynamic");
        island.setVisibility("persistent".equals(mode) ? View.VISIBLE : View.GONE);

        if ("persistent".equals(mode)) {
            island.setText("");
        }

        try {
            wm.updateViewLayout(island, params);
        } catch (Exception ignored) {}
    }

    private int dp(float value) {
        return (int)(value * getResources().getDisplayMetrics().density);
    }

    @Override
public int onStartCommand(Intent intent, int flags, int startId) {
    applySettings();

    if (intent != null &&
        "com.weka.island.TEST_ISLAND".equals(intent.getAction())) {
        showNotification("DYNX\nDynamic Island is working!");
    }

    return START_STICKY;
}

    @Override
    public void onDestroy() {
        if (hideTask != null) handler.removeCallbacks(hideTask);

        if (receiver != null) {
            try {
                unregisterReceiver(receiver);
            } catch (Exception ignored) {}
        }

        if (added && island != null) {
            try {
                wm.removeView(island);
            } catch (Exception ignored) {}
            added = false;
        }

        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
