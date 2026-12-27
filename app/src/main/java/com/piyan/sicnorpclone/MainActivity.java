package com.piyan.sicnorpclone;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private final StringBuilder number = new StringBuilder();
    private TextView tvDialedNumber;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvDialedNumber = findViewById(R.id.tvDialedNumber);

        int[] keyIds = {
                R.id.key1, R.id.key2, R.id.key3,
                R.id.key4, R.id.key5, R.id.key6,
                R.id.key7, R.id.key8, R.id.key9,
                R.id.keyStar, R.id.key0, R.id.keyHash
        };
        String[] keyValues = {
                "1", "2", "3",
                "4", "5", "6",
                "7", "8", "9",
                "*", "0", "#"
        };

        for (int i = 0; i < keyIds.length; i++) {
            final String value = keyValues[i];
            View key = findViewById(keyIds[i]);
            if (key != null) {
                key.setOnClickListener(v -> appendDigit(value));
            }
        }

        ImageView btnBackspace = findViewById(R.id.btnBackspace);
        if (btnBackspace != null) {
            btnBackspace.setOnClickListener(v -> {
                if (number.length() > 0) {
                    number.deleteCharAt(number.length() - 1);
                    updateNumber();
                }
            });
        }

        Button btnCall = findViewById(R.id.btnCall);
        if (btnCall != null) {
            btnCall.setOnClickListener(v -> dial());
        }

        View searchBar = findViewById(R.id.searchBar);
        if (searchBar != null) {
            searchBar.setOnClickListener(v ->
                    startActivity(new Intent(this, HistoryActivity.class)));
        }

        View row1 = findViewById(R.id.recentRow1);
        if (row1 != null) {
            row1.setOnClickListener(v -> dialNumber("2125550147"));
        }

        View row2 = findViewById(R.id.recentRow2);
        if (row2 != null) {
            row2.setOnClickListener(v -> dialNumber("2125550119"));
        }

        ImageView row1Message = findViewById(R.id.row1Message);
        if (row1Message != null) {
            row1Message.setOnClickListener(v -> openSms("2125550147"));
        }

        ImageView row2Message = findViewById(R.id.row2Message);
        if (row2Message != null) {
            row2Message.setOnClickListener(v -> openSms("2125550119"));
        }

        ImageView row1Info = findViewById(R.id.row1Info);
        if (row1Info != null) {
            row1Info.setOnClickListener(v -> openContactInfo("John Pork", "2125550147"));
        }

        ImageView row2Info = findViewById(R.id.row2Info);
        if (row2Info != null) {
            row2Info.setOnClickListener(v -> openContactInfo("John Doe", "2125550119"));
        }

        ImageView dialpadSwitch = findViewById(R.id.btnDialpadSwitch);
        if (dialpadSwitch != null) {
            dialpadSwitch.setOnClickListener(v ->
                    startActivity(new Intent(this, HistoryActivity.class)));
        }
    }

    private void appendDigit(String value) {
        if (number.length() < 20) {
            number.append(value);
            updateNumber();
        }
    }

    private void updateNumber() {
        tvDialedNumber.setText(number.toString());
    }

    private void dial() {
        String target = number.toString().trim();
        if (target.isEmpty()) {
            return;
        }
        dialNumber(target);
    }

    private void dialNumber(String target) {
        Intent intent = new Intent(Intent.ACTION_DIAL);
        intent.setData(Uri.parse("tel:" + Uri.encode(target)));
        startActivity(intent);
    }

    private void openSms(String target) {
        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("smsto:" + target));
        startActivity(intent);
    }

    private void openContactInfo(String name, String phone) {
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setData(Uri.parse("tel:" + phone));
        startActivity(intent);
    }
}