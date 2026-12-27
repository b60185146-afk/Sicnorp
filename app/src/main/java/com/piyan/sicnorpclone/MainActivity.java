package com.piyan.sicnorpclone;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private final StringBuilder number = new StringBuilder();
    private TextView tvDialedNumber;
    private TextView tvDialedHint;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvDialedNumber = findViewById(R.id.tvDialedNumber);
        tvDialedHint = findViewById(R.id.tvDialedHint);

        int[] keys = {R.id.key0, R.id.key1, R.id.key2, R.id.key3, R.id.key4,
                R.id.key5, R.id.key6, R.id.key7, R.id.key8, R.id.key9,
                R.id.keyStar, R.id.keyHash};

        String[] labels = {"0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "*", "#"};

        for (int i = 0; i < keys.length; i++) {
            final String label = labels[i];
            Button b = findViewById(keys[i]);
            if (b != null) {
                b.setOnClickListener(v -> appendDigit(label));
            }
        }

        Button btnBackspace = findViewById(R.id.btnBackspace);
        btnBackspace.setOnClickListener(v -> {
            if (number.length() > 0) {
                number.deleteCharAt(number.length() - 1);
                updateDisplay();
            }
        });

        Button btnCall = findViewById(R.id.btnCall);
        btnCall.setOnClickListener(v -> {
            String num = number.toString().trim();
            if (num.isEmpty()) return;
            Intent i = new Intent(Intent.ACTION_DIAL);
            i.setData(Uri.parse("tel:" + num));
            startActivity(i);
        });

        Button btnSicnorp = findViewById(R.id.btnSicnorp);
        btnSicnorp.setOnClickListener(v -> {
            String num = number.toString().trim();
            if (num.isEmpty()) return;
            Prefs prefs = new Prefs(this);
            prefs.setNumber(num);
            tvDialedHint.setText("Sicnorp: " + prefs.getDelaySeconds() + " sn sonra aranacak");
        });

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_dial);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_contacts) {
                startActivity(new Intent(this, ContactsActivity.class));
                overridePendingTransition(0, 0);
                return true;
            }
            if (id == R.id.nav_settings) {
                startActivity(new Intent(this, SettingsActivity.class));
                overridePendingTransition(0, 0);
                return true;
            }
            return true;
        });

        updateDisplay();
    }

    private void appendDigit(String d) {
        if (number.length() >= 20) return;
        number.append(d);
        updateDisplay();
    }

    private void updateDisplay() {
        tvDialedNumber.setText(number.toString());
        if (number.length() == 0) {
            tvDialedHint.setText("Numara gir veya kisi sec");
        } else {
            tvDialedHint.setText(number.length() + " hane");
        }
    }
}