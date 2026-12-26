package com.piyan.sicnorpclone;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context ctx, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            Prefs p = new Prefs(ctx);
            if (p.isEnabled() && !p.getNumber().isEmpty()) {
                RecallScheduler.schedule(ctx, p.getNumber(), p.getDelaySeconds());
            }
        }
    }
}