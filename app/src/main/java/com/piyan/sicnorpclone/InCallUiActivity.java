package com.piyan.sicnorpclone;

import android.app.KeyguardManager;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import android.telecom.Call;

public class InCallUiActivity extends AppCompatActivity {

    private Prefs prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_incall);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
        } else {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                    | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);
        }
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        prefs = new Prefs(this);

        TextView tvNumber = findViewById(R.id.tvNumber);
        Call call = SicnorpInCallService.getActiveCall();
        if (call != null && call.getDetails() != null) {
            tvNumber.setText(call.getDetails().getHandle() != null
                    ? call.getDetails().getHandle().getSchemeSpecificPart()
                    : "Arama");
        } else {
            tvNumber.setText("Arama");
        }

        Button btnEnd = findViewById(R.id.btnEnd);
        btnEnd.setOnClickListener(v -> {
            SicnorpInCallService.endActiveCall();
            finish();
        });

        Button btnSnooze = findViewById(R.id.btnSnooze);
        btnSnooze.setOnClickListener(v -> {
            String number = prefs.getNumber();
            int delay = prefs.getDelaySeconds();
            if (number.isEmpty()) {
                Toast.makeText(this, "Once numara kaydet", Toast.LENGTH_SHORT).show();
                return;
            }
            SicnorpInCallService.endActiveCall();
            RecallScheduler.schedule(this, number, delay);
            Toast.makeText(this, "Arama " + delay + " sn sonra tekrar edilecek",
                    Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}