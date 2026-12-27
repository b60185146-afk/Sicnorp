package com.piyan.sicnorpclone;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.os.Bundle;
import android.provider.CallLog;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        LinearLayout container = findViewById(R.id.historyContainer);
        loadAllHistory(container);
    }

    private void loadAllHistory(LinearLayout container) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CALL_LOG)
                != PackageManager.PERMISSION_GRANTED) {
            TextView tv = new TextView(this);
            tv.setText("Call log permission needed");
            tv.setTextColor(getResources().getColor(R.color.md_text_dim, getTheme()));
            tv.setPadding(40, 40, 40, 40);
            container.addView(tv);
            return;
        }

        Cursor cursor = getContentResolver().query(
                CallLog.Calls.CONTENT_URI,
                new String[]{
                        CallLog.Calls.CACHED_NAME,
                        CallLog.Calls.NUMBER,
                        CallLog.Calls.TYPE,
                        CallLog.Calls.DATE,
                        CallLog.Calls.DURATION
                },
                null, null,
                CallLog.Calls.DATE + " DESC");

        if (cursor == null) return;

        SimpleDateFormat sdf = new SimpleDateFormat("h:mm a", Locale.US);
        int count = 0;

        while (cursor.moveToNext() && count < 200) {
            String name = cursor.getString(cursor.getColumnIndexOrThrow(CallLog.Calls.CACHED_NAME));
            String number = cursor.getString(cursor.getColumnIndexOrThrow(CallLog.Calls.NUMBER));
            int type = cursor.getInt(cursor.getColumnIndexOrThrow(CallLog.Calls.TYPE));
            long date = cursor.getLong(cursor.getColumnIndexOrThrow(CallLog.Calls.DATE));
            long duration = cursor.getLong(cursor.getColumnIndexOrThrow(CallLog.Calls.DURATION));

            if (number == null) number = "";
            if (name == null || name.trim().isEmpty()) name = number;

            int arrowRes;
            boolean missed = false;
            switch (type) {
                case CallLog.Calls.INCOMING_TYPE:
                    arrowRes = R.drawable.ic_arrow_in;
                    break;
                case CallLog.Calls.OUTGOING_TYPE:
                    arrowRes = R.drawable.ic_arrow_out;
                    break;
                case CallLog.Calls.MISSED_TYPE:
                    arrowRes = R.drawable.ic_arrow_missed;
                    missed = true;
                    break;
                default:
                    arrowRes = R.drawable.ic_arrow_neutral;
                    break;
            }

            String time = sdf.format(new Date(date));
            if (duration > 0) {
                time = time + " · " + formatDuration(duration);
            }

            View row = LayoutInflater.from(this).inflate(
                    R.layout.row_history, container, false);
            TextView tvName = row.findViewById(R.id.rowName);
            TextView tvNumber = row.findViewById(R.id.rowNumber);
            TextView tvTime = row.findViewById(R.id.rowTime);
            ImageView ivArrow = row.findViewById(R.id.rowArrow);
            ImageView ivMessage = row.findViewById(R.id.rowMessage);
            ImageView ivInfo = row.findViewById(R.id.rowInfo);

            tvName.setText(name);
            tvNumber.setText(number);
            tvTime.setText(time);
            ivArrow.setImageResource(arrowRes);

            if (missed) {
                tvName.setTextColor(getResources().getColor(
                        R.color.md_arrow_missed, getTheme()));
            }

            final String finalName = name;
            final String finalNumber = number;

            row.setOnClickListener(v -> {
                Intent intent = new Intent(this, InCallActivity.class);
                intent.putExtra("name", finalName);
                intent.putExtra("number", finalNumber);
                startActivity(intent);
            });

            ivMessage.setOnClickListener(v -> {
                Intent intent = new Intent(Intent.ACTION_SENDTO);
                intent.setData(android.net.Uri.parse("smsto:" + finalNumber));
                startActivity(intent);
            });

            ivInfo.setOnClickListener(v -> {
                Intent intent = new Intent(this, ContactDetailActivity.class);
                intent.putExtra("name", finalName);
                intent.putExtra("number", finalNumber);
                startActivity(intent);
            });

            container.addView(row);
            count++;
        }

        cursor.close();

        if (count == 0) {
            TextView tv = new TextView(this);
            tv.setText("No call history");
            tv.setTextColor(getResources().getColor(R.color.md_text_dim, getTheme()));
            tv.setPadding(40, 40, 40, 40);
            container.addView(tv);
        }
    }

    private String formatDuration(long seconds) {
        if (seconds < 60) return seconds + "s";
        long m = seconds / 60;
        long s = seconds % 60;
        return m + "m " + s + "s";
    }
}