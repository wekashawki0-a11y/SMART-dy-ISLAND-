package com.weka.island;

import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import android.app.Notification;
import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;

public class IslandNotificationService extends NotificationListenerService {

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {
        if (sbn == null || sbn.getNotification() == null) return;

        String packageName = sbn.getPackageName();

        SharedPreferences apps = getSharedPreferences("DYNX_APPS", MODE_PRIVATE);
        if (!apps.getBoolean(packageName, false)) return;

        Bundle extras = sbn.getNotification().extras;
        if (extras == null) return;

        CharSequence titleValue = extras.getCharSequence(Notification.EXTRA_TITLE);
        CharSequence textValue = extras.getCharSequence(Notification.EXTRA_BIG_TEXT);

        if (textValue == null) {
            textValue = extras.getCharSequence(Notification.EXTRA_TEXT);
        }

        String title = titleValue == null ? "" : titleValue.toString();
        String message = textValue == null ? "" : textValue.toString();

        SharedPreferences data = getSharedPreferences("DYNX_DATA", MODE_PRIVATE);
        data.edit()
            .putString("notification_app", packageName)
            .putString("notification_title", title)
            .putString("notification_text", message)
            .putLong("notification_time", System.currentTimeMillis())
            .apply();

        Intent update = new Intent("com.weka.island.NOTIFICATION_UPDATE");
        update.setPackage(getPackageName());
        update.putExtra("package", packageName);
        update.putExtra("title", title);
        update.putExtra("message", message);
        sendBroadcast(update);
    }
}
