package com.piyan.sicnorpclone;

import android.app.KeyguardManager;
import android.content.Context;
import android.content.Intent;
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
    private String source = "gsm";
    private String callerName = "";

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

        Intent intent = getIntent();
        if (intent != null) {
            if (intent.hasExtra("source")) source = intent.getStringExtra("source");
            if (intent.hasExtra("caller")) callerName = intent.getStringExtra("caller");
        }

        TextView tvNumber = findViewById(R.id.tvNumber);
        TextView tvSource = findViewById(R.id.tvSource);
        TextView tvSub = findViewById(R.id.tvSub);

        if ("gsm".equals(source)) {
            Call call = SicnorpInCallService.getActiveCall();
            if (call != null && call.getDetails() != null) {
                tvNumber.setText(call.getDetails().getHandle() != null
                        ? call.getDetails().getHandle().getSchemeSpecificPart()
                        : "Arama");
            } else {
                tvNumber.setText("Arama");
            }
            if (tvSource != null) tvSource.setText("Telefon aramasi");
            if (tvSub != null) tvSub.setText("Gelen sesli arama");
        } else {
            tvNumber.setText(callerName.isEmpty() ? "Arama" : callerName);
            if (tvSource != null) {
                if ("com.whatsapp".equals(source)) tvSource.setText("WhatsApp aramasi");
                else if ("org.telegram.messenger".equals(source)) tvSource.setText("Telegram aramasi");
                else tvSource.setText("Internet aramasi");
            }
            if (tvSub != null) tvSub.setText("Gelen sesli arama");
        }

        Button btnEnd = findViewById(R.id.btnEnd);
        btnEnd.setOnClickListener(v -> {
            if ("gsm".equals(source)) SicnorpInCallService.endActiveCall();
            finish();
        });

        Button btnAccept = findViewById(R.id.btnAccept);
        btnAccept.setOnClickListener(v -> {
            if ("gsm".equals(source)) {
                SicnorpInCallService.answerActiveCall();
                finish();
            } else {
                Intent launch = getPackageManager().getLaunchIntentForPackage(source);
                if (launch != null) {
                    launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(launch);
                }
                finish();
            }
        });

        Button btnSnooze = findViewById(R.id.btnSnooze);
        btnSnooze.setOnClickListener(v -> {
            String number = prefs.getNumber();
            int delay = prefs.getDelaySeconds();
            if (number.isEmpty()) {
                Toast.makeText(this, "Once numara kaydet", Toast.LENGTH_SHORT).show();
                return;
            }
            if ("gsm".equals(source)) SicnorpInCallService.endActiveCall();
            RecallScheduler.schedule(this, number, delay);
            Toast.makeText(this, "Arama " + delay + " sn sonra tekrar edilecek",
                    Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}