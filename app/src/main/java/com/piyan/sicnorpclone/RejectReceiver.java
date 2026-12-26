package com.piyan.sicnorpclone;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class RejectReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent != null && "SICNORP_REJECT".equals(intent.getAction())) {
            NotificationHelper.cancel(context);
        }
    }
}