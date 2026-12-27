package com.piyan.sicnorpclone;

import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.CallLog;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ContactDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contact_detail);

        String name = getIntent().getStringExtra("name");
        String number = getIntent().getStringExtra("number");
        if (name == null || name.trim().isEmpty()) name = number;
        if (number == null) number = "";
        final String target = number;
        final String displayName = name;

        TextView tvName = findViewById(R.id.detailName);
        TextView tvNumber = findViewById(R.id.detailNumber);
        tvName.setText(displayName);
        tvNumber.setText(target);

        View call = findViewById(R.id.detailCall);
        call.setOnClickListener(v -> dial(displayName, target));

        View msg = findViewById(R.id.detailMessage);
        msg.setOnClickListener(v -> openSms(target));

        LinearLayout history = findViewById(R.id.detailHistory);
        loadHistory(history, target);
    }

    private void loadHistory(LinearLayout container, String number) {
        if (number.trim().isEmpty()) return;

        Cursor cursor = getContentResolver().query(
                CallLog.Calls.CONTENT_URI,
                new String[]{
                        CallLog.Calls.CACHED_NAME,
                        CallLog.Calls.NUMBER,
                        CallLog.Calls.TYPE,
                        CallLog.Calls.DATE,
                        CallLog.Calls.DURATION
                },
                CallLog.Calls.NUMBER + " = ?",
                new String[]{number},
                CallLog.Calls.DATE + " DESC");

        if (cursor == null) return;

        SimpleDateFormat sdf = new SimpleDateFormat("h:mm a", Locale.US);
        int count = 0;

        while (cursor.moveToNext() && count < 20) {
            String n = cursor.getString(cursor.getColumnIndexOrThrow(CallLog.Calls.CACHED_NAME));
            int type = cursor.getInt(cursor.getColumnIndexOrThrow(CallLog.Calls.TYPE));
            long date = cursor.getLong(cursor.getColumnIndexOrThrow(CallLog.Calls.DATE));
            long duration = cursor.getLong(cursor.getColumnIndexOrThrow(CallLog.Calls.DURATION));

            if (n == null || n.trim().isEmpty()) n = number;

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

            View row = LayoutInflater.from(this).inflate(R.layout.row_history, container, false);
            TextView tvName = row.findViewById(R.id.rowName);
            TextView tvNumber = row.findViewById(R.id.rowNumber);
            TextView tvTime = row.findViewById(R.id.rowTime);
            ImageView ivArrow = row.findViewById(R.id.rowArrow);

            tvName.setText(n);
            tvNumber.setText(number);
            tvTime.setText(time);
            ivArrow.setImageResource(arrowRes);

            if (missed) {
                tvName.setTextColor(getResources().getColor(R.color.md_arrow_missed, getTheme()));
            }

            row.setOnClickListener(v -> dial(n, number));
            container.addView(row);
            count++;
        }

        cursor.close();

        if (count == 0) {
            TextView empty = new TextView(this);
            empty.setText("No calls with this number");
            empty.setTextColor(getResources().getColor(R.color.md_text_dim, getTheme()));
            empty.setPadding(0, 16, 0, 0);
            container.addView(empty);
        }
    }

    private String formatDuration(long seconds) {
        if (seconds < 60) return seconds + "s";
        long m = seconds / 60;
        long s = seconds % 60;
        return m + "m " + s + "s";
    }

    private void dial(String name, String target) {
        if (target == null || target.trim().isEmpty()) return;
        Intent intent = new Intent(this, InCallActivity.class);
        intent.putExtra("name", name);
        intent.putExtra("number", target);
        startActivity(intent);
    }

    private void openSms(String target) {
        if (target == null || target.trim().isEmpty()) return;
        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("smsto:" + target));
        startActivity(intent);
    }
}