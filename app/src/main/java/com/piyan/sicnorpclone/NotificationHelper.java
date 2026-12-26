package com.piyan.sicnorpclone;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.widget.RemoteViews;

import androidx.core.app.NotificationCompat;

public class NotificationHelper {

    public static final String CHANNEL_ID = "sicnorp_call";
    public static final int NOTIF_ID = 4201;

    public static void showCallNotification(Context ctx, String caller, String source) {
        NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel ch = new NotificationChannel(
                    CHANNEL_ID, "Sicnorp Aramalar", NotificationManager.IMPORTANCE_HIGH);
            ch.setDescription("Gelen arama bildirimleri");
            nm.createNotificationChannel(ch);
        }

        Intent openUi = new Intent(ctx, InCallUiActivity.class);
        openUi.putExtra("caller", caller);
        openUi.putExtra("source", source);
        openUi.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        PendingIntent piSicnorp = PendingIntent.getActivity(ctx, 1, openUi,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Intent answer = ctx.getPackageManager().getLaunchIntentForPackage(source);
        PendingIntent piAnswer;
        if (answer != null) {
            answer.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            piAnswer = PendingIntent.getActivity(ctx, 2, answer,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        } else {
            piAnswer = piSicnorp;
        }

        Intent reject = new Intent(ctx, RejectReceiver.class);
        reject.setAction("SICNORP_REJECT");
        PendingIntent piReject = PendingIntent.getBroadcast(ctx, 3, reject,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        RemoteViews rv = new RemoteViews(ctx.getPackageName(), R.layout.notification_call);
        rv.setTextViewText(R.id.ntvCaller, caller.isEmpty() ? "Arama" : caller);
        rv.setTextViewText(R.id.ntvSub, sourceLabel(source));
        rv.setOnClickPendingIntent(R.id.nbtnReject, piReject);
        rv.setOnClickPendingIntent(R.id.nbtnSicnorp, piSicnorp);
        rv.setOnClickPendingIntent(R.id.nbtnAnswer, piAnswer);

        Notification n = new NotificationCompat.Builder(ctx, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.sym_action_call)
                .setCustomContentView(rv)
                .setCustomBigContentView(rv)
                .setStyle(new NotificationCompat.DecoratedCustomViewStyle())
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_CALL)
                .setAutoCancel(true)
                .setContentIntent(piSicnorp)
                .build();

        nm.notify(NOTIF_ID, n);
    }

    private static String sourceLabel(String source) {
        if ("com.whatsapp".equals(source)) return "WhatsApp aramasi";
        if ("org.telegram.messenger".equals(source)) return "Telegram aramasi";
        if ("gsm".equals(source)) return "Telefon aramasi";
        return "Internet aramasi";
    }

    public static void cancel(Context ctx) {
        NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
        nm.cancel(NOTIF_ID);
    }
}