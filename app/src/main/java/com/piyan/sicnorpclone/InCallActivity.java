package com.piyan.sicnorpclone;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.telecom.TelecomManager;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class InCallActivity extends AppCompatActivity {

    private static final int REQ_CALL = 2001;
    private String number;
    private TextView status;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private int seconds = 0;
    private boolean running = false;

    private final Runnable ticker = new Runnable() {
        @Override
        public void run() {
            if (!running) return;
            seconds++;
            status.setText(formatTime(seconds));
            handler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_incall);

        String name = getIntent().getStringExtra("name");
        number = getIntent().getStringExtra("number");
        if (name == null || name.trim().isEmpty()) name = number;
        if (number == null) number = "";

        TextView tvName = findViewById(R.id.incallName);
        TextView tvNumber = findViewById(R.id.incallNumber);
        status = findViewById(R.id.incallStatus);

        tvName.setText(name);
        tvNumber.setText(number);
        status.setText("Calling…");

        View end = findViewById(R.id.incallEnd);
        end.setOnClickListener(v -> endCall());

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
                == PackageManager.PERMISSION_GRANTED) {
            placeCall();
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CALL_PHONE}, REQ_CALL);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_CALL) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                placeCall();
            } else {
                status.setText("Permission denied");
            }
        }
    }

    private void placeCall() {
        if (number == null || number.trim().isEmpty()) {
            status.setText("No number");
            return;
        }
        try {
            Intent intent = new Intent(Intent.ACTION_CALL);
            intent.setData(Uri.parse("tel:" + Uri.encode(number)));
            startActivity(intent);
            running = true;
            handler.postDelayed(ticker, 1000);
        } catch (SecurityException e) {
            status.setText("Call permission required");
        } catch (Exception e) {
            status.setText("Cannot place call");
        }
    }

    private void endCall() {
        running = false;
        handler.removeCallbacks(ticker);
        try {
            TelecomManager tm = (TelecomManager) getSystemService(TELECOM_SERVICE);
            if (tm != null && ActivityCompat.checkSelfPermission(this,
                    Manifest.permission.ANSWER_PHONE_CALLS) == PackageManager.PERMISSION_GRANTED) {
                tm.endCall();
            }
        } catch (Exception ignored) {
        }
        finish();
    }

    private String formatTime(int sec) {
        int m = sec / 60;
        int s = sec % 60;
        return String.format("%02d:%02d", m, s);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        running = false;
        handler.removeCallbacks(ticker);
    }
}