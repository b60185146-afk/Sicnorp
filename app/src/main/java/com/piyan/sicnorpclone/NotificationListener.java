package com.piyan.sicnorpclone;

import android.app.Notification;
import android.content.Intent;
import android.os.Bundle;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;

public class NotificationListener extends NotificationListenerService {

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {
        String pkg = sbn.getPackageName();
        if (!pkg.equals("com.whatsapp") && !pkg.equals("org.telegram.messenger")) return;

        Notification n = sbn.getNotification();
        if (n == null) return;

        Bundle extras = n.extras;
        String title = extras.getCharSequence(Notification.EXTRA_TITLE) != null
                ? extras.getCharSequence(Notification.EXTRA_TITLE).toString() : "";
        String text = extras.getCharSequence(Notification.EXTRA_TEXT) != null
                ? extras.getCharSequence(Notification.EXTRA_TEXT).toString() : "";

        String all = (title + " " + text).toLowerCase();
        boolean isCall = all.contains("call") || all.contains("arama")
                || all.contains("calling") || all.contains("arıyor");

        if (!isCall) return;

        Intent i = new Intent(this, InCallUiActivity.class);
        i.putExtra("caller", title);
        i.putExtra("source", pkg);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(i);
    }
}