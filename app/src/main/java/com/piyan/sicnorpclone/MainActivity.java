package com.piyan.sicnorpclone;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.telecom.TelecomManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

public class MainActivity extends AppCompatActivity {

    private EditText etNumber;
    private EditText etDelay;
    private Prefs prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        prefs = new Prefs(this);
        etNumber = findViewById(R.id.etNumber);
        etDelay = findViewById(R.id.etDelay);

        etNumber.setText(prefs.getNumber());
        etDelay.setText(String.valueOf(prefs.getDelaySeconds()));

        Button btnSave = findViewById(R.id.btnSave);
        btnSave.setOnClickListener(v -> save());

        Button btnCall = findViewById(R.id.btnCall);
        btnCall.setOnClickListener(v -> testCall());

        Button btnDefault = findViewById(R.id.btnDefault);
        btnDefault.setOnClickListener(v -> requestDefaultDialer());

        Button btnPerms = findViewById(R.id.btnPerms);
        btnPerms.setOnClickListener(v -> requestPermissions());

        requestPermissions();
    }

    private void save() {
        String num = etNumber.getText().toString().trim();
        String delayStr = etDelay.getText().toString().trim();
        int delay = 30;
        try {
            delay = Integer.parseInt(delayStr);
        } catch (Exception ignored) {
        }
        if (delay < 5) delay = 5;
        if (delay > 3600) delay = 3600;

        prefs.setNumber(num);
        prefs.setDelaySeconds(delay);
        Toast.makeText(this, "Kaydedildi", Toast.LENGTH_SHORT).show();
    }

    private void testCall() {
        String num = etNumber.getText().toString().trim();
        if (num.isEmpty()) {
            Toast.makeText(this, "Once numara gir", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent i = new Intent(Intent.ACTION_CALL);
        i.setData(Uri.parse("tel:" + Uri.encode(num)));
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions();
            return;
        }
        startActivity(i);
    }

    private void requestDefaultDialer() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            TelecomManager tm = (TelecomManager) getSystemService(TELECOM_SERVICE);
            if (tm != null && !getPackageName().equals(tm.getDefaultDialerPackage())) {
                Intent i = new Intent(TelecomManager.ACTION_CHANGE_DEFAULT_DIALER);
                i.putExtra(TelecomManager.EXTRA_CHANGE_DEFAULT_DIALER_PACKAGE_NAME, getPackageName());
                startActivity(i);
            } else {
                Toast.makeText(this, "Zaten varsayilan telefon", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void requestPermissions() {
        String[] perms = {
                Manifest.permission.CALL_PHONE,
                Manifest.permission.READ_PHONE_STATE,
                Manifest.permission.READ_CONTACTS
        };
        boolean need = false;
        for (String p : perms) {
            if (ActivityCompat.checkSelfPermission(this, p) != PackageManager.PERMISSION_GRANTED) {
                need = true;
                break;
            }
        }
        if (need) {
            ActivityCompat.requestPermissions(this, perms, 100);
        }
    }
}