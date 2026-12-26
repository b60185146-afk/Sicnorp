package com.piyan.sicnorpclone;

import android.content.Intent;
import android.os.Build;
import android.telecom.Call;
import android.telecom.InCallService;
import android.telecom.TelecomManager;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

public class SicnorpInCallService extends InCallService {

    public static final String TAG = "SicnorpInCall";
    private static SicnorpInCallService instance;
    private final List<Call> calls = new ArrayList<>();

    private final Call.Callback callback = new Call.Callback() {
        @Override
        public void onStateChanged(Call call, int state) {
            updateUi();
        }
    };

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
    }

    @Override
    public void onCallAdded(Call call) {
        super.onCallAdded(call);
        call.registerCallback(callback);
        calls.add(call);
        updateUi();
    }

    @Override
    public void onCallRemoved(Call call) {
        super.onCallRemoved(call);
        call.unregisterCallback(callback);
        calls.remove(call);
        updateUi();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        instance = null;
    }

    private void updateUi() {
        Call active = getActiveCall();
        if (active == null) {
            return;
        }
        Intent i = new Intent(this, InCallUiActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(i);
    }

    public static Call getActiveCall() {
        if (instance == null) return null;
        for (Call c : instance.calls) {
            int s = c.getState();
            if (s == Call.STATE_ACTIVE || s == Call.STATE_RINGING
                    || s == Call.STATE_DIALING || s == Call.STATE_HOLDING) {
                return c;
            }
        }
        return null;
    }

    public static void endActiveCall() {
        Call c = getActiveCall();
        if (c == null) return;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            c.disconnect();
        } else {
            if (instance != null) {
                TelecomManager tm = (TelecomManager) instance.getSystemService(TELECOM_SERVICE);
                if (tm != null) {
                    try {
                        tm.endCall();
                    } catch (Exception e) {
                        Log.w(TAG, "endCall failed", e);
                    }
                }
            }
        }
    }

    public static void holdActiveCall() {
        Call c = getActiveCall();
        if (c != null) {
            c.hold();
        }
    }

    public static void answerCall() {
        Call c = getActiveCall();
        if (c != null) {
            c.answer(0);
        }
    }
}