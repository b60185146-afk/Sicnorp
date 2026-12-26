package com.piyan.sicnorpclone;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;

public class RecallReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context ctx, Intent intent) {
        String number = intent.getStringExtra("number");
        if (number == null || number.trim().isEmpty()) {
            number = new Prefs(ctx).getNumber();
        }
        if (number == null || number.trim().isEmpty()) return;

        Intent call = new Intent(Intent.ACTION_CALL);
        call.setData(Uri.parse("tel:" + Uri.encode(number.trim())));
        call.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            ctx.startActivity(call);
        } catch (Exception ignored) {
        }
    }
}