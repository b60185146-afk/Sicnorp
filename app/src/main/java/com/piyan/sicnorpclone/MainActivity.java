package com.piyan.sicnorpclone;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.CallLog;
import android.provider.ContactsContract;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final int REQ_PERMS = 1001;

    private EditText dialedNumber;
    private EditText searchInput;
    private LinearLayout recentContainer;
    private LinearLayout contactResults;
    private TextView recentTitle;

    private final StringBuilder dialBuffer = new StringBuilder();
    private final SimpleDateFormat timeFormat = new SimpleDateFormat("h:mm a", Locale.US);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dialedNumber = findViewById(R.id.dialedNumber);
        searchInput = findViewById(R.id.searchInput);
        recentContainer = findViewById(R.id.recentContainer);
        contactResults = findViewById(R.id.contactResults);
        recentTitle = findViewById(R.id.recentTitle);

        setupDialPad();
        setupSearch();
        setupCallButton();

        findViewById(R.id.btnHistory).setOnClickListener(v ->
                startActivity(new Intent(this, HistoryActivity.class)));

        findViewById(R.id.btnBackspace).setOnClickListener(v -> backspace());

        requestPermissionsIfNeeded();
        loadRecentCalls();
    }

    // ---------- Permissions ----------

    private void requestPermissionsIfNeeded() {
        List<String> needed = new ArrayList<>();
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CALL_LOG)
                != PackageManager.PERMISSION_GRANTED) {
            needed.add(Manifest.permission.READ_CALL_LOG);
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS)
                != PackageManager.PERMISSION_GRANTED) {
            needed.add(Manifest.permission.READ_CONTACTS);
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
                != PackageManager.PERMISSION_GRANTED) {
            needed.add(Manifest.permission.CALL_PHONE);
        }
        if (!needed.isEmpty()) {
            ActivityCompat.requestPermissions(this,
                    needed.toArray(new String[0]), REQ_PERMS);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_PERMS) {
            loadRecentCalls();
        }
    }

    // ---------- Dial pad ----------

    private void setupDialPad() {
        int[] keys = {
                R.id.key0, R.id.key1, R.id.key2, R.id.key3, R.id.key4,
                R.id.key5, R.id.key6, R.id.key7, R.id.key8, R.id.key9,
                R.id.keyStar, R.id.keyHash
        };
        String[] values = {"0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "*", "#"};

        for (int i = 0; i < keys.length; i++) {
            final String value = values[i];
            View key = findViewById(keys[i]);
            if (key != null) {
                key.setOnClickListener(v -> appendDigit(value));
            }
        }
    }

    private void appendDigit(String digit) {
        dialBuffer.append(digit);
        dialedNumber.setText(dialBuffer.toString());
    }

    private void backspace() {
        if (dialBuffer.length() > 0) {
            dialBuffer.deleteCharAt(dialBuffer.length() - 1);
            dialedNumber.setText(dialBuffer.toString());
        }
    }

    // ---------- Search ----------

    private void setupSearch() {
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim();
                if (query.isEmpty()) {
                    contactResults.setVisibility(View.GONE);
                    contactResults.removeAllViews();
                    recentContainer.setVisibility(View.VISIBLE);
                    recentTitle.setVisibility(View.VISIBLE);
                } else {
                    showContactResults(query);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        findViewById(R.id.searchCall).setOnClickListener(v -> {
            String query = searchInput.getText().toString().trim();
            if (!query.isEmpty()) {
                dial(query, query);
            }
        });
    }

    private void showContactResults(String query) {
        contactResults.removeAllViews();
        contactResults.setVisibility(View.VISIBLE);
        recentContainer.setVisibility(View.GONE);
        recentTitle.setVisibility(View.GONE);

        Cursor cursor = getContentResolver().query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                new String[]{
                        ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                        ContactsContract.CommonDataKinds.Phone.NUMBER
                },
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " LIKE ? OR "
                        + ContactsContract.CommonDataKinds.Phone.NUMBER + " LIKE ?",
                new String[]{"%" + query + "%", "%" + query + "%"},
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC");

        if (cursor == null) {
            addEmptyResult("No contacts found");
            return;
        }

        int count = 0;
        while (cursor.moveToNext() && count < 30) {
            String name = cursor.getString(cursor.getColumnIndexOrThrow(
                    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME));
            String number = cursor.getString(cursor.getColumnIndexOrThrow(
                    ContactsContract.CommonDataKinds.Phone.NUMBER));

            if (name == null || name.trim().isEmpty()) name = number;
            if (number == null) number = "";

            View row = LayoutInflater.from(this).inflate(
                    R.layout.row_history, contactResults, false);
            TextView tvName = row.findViewById(R.id.rowName);
            TextView tvNumber = row.findViewById(R.id.rowNumber);
            TextView tvTime = row.findViewById(R.id.rowTime);
            ImageView ivArrow = row.findViewById(R.id.rowArrow);
            ImageView ivMessage = row.findViewById(R.id.rowMessage);
            ImageView ivInfo = row.findViewById(R.id.rowInfo);

            tvName.setText(name);
            tvNumber.setText(number);
            tvTime.setVisibility(View.GONE);
            ivArrow.setVisibility(View.GONE);
            ivMessage.setVisibility(View.GONE);
            ivInfo.setVisibility(View.GONE);

            final String finalName = name;
            final String finalNumber = number;
            row.setOnClickListener(v -> dial(finalName, finalNumber));
            contactResults.addView(row);
            count++;
        }

        cursor.close();

        if (count == 0) {
            addEmptyResult("No contacts found");
        }
    }

    private void addEmptyResult(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(getResources().getColor(R.color.md_text_dim, getTheme()));
        tv.setPadding(40, 24, 40, 24);
        contactResults.addView(tv);
    }

    // ---------- Recent calls ----------

    private void loadRecentCalls() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CALL_LOG)
                != PackageManager.PERMISSION_GRANTED) {
            recentTitle.setText("Recent calls (permission needed)");
            return;
        }

        recentContainer.removeAllViews();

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

        if (cursor == null) {
            recentTitle.setText("Recent calls (0)");
            return;
        }

        int count = 0;
        while (cursor.moveToNext() && count < 15) {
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

            String time = timeFormat.format(new Date(date));
            if (duration > 0) {
                time = time + " · " + formatDuration(duration);
            }

            View row = LayoutInflater.from(this).inflate(
                    R.layout.row_history, recentContainer, false);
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

            row.setOnClickListener(v -> dial(finalName, finalNumber));

            ivMessage.setOnClickListener(v -> openSms(finalNumber));

            ivInfo.setOnClickListener(v -> {
                Intent intent = new Intent(this, ContactDetailActivity.class);
                intent.putExtra("name", finalName);
                intent.putExtra("number", finalNumber);
                startActivity(intent);
            });

            recentContainer.addView(row);
            count++;
        }

        cursor.close();
        recentTitle.setText("Recent calls (" + count + ")");
    }

    private String formatDuration(long seconds) {
        if (seconds < 60) return seconds + "s";
        long m = seconds / 60;
        long s = seconds % 60;
        return m + "m " + s + "s";
    }

    // ---------- Call ----------

    private void setupCallButton() {
        findViewById(R.id.btnCall).setOnClickListener(v -> {
            String number = dialBuffer.toString().trim();
            if (number.isEmpty()) {
                number = searchInput.getText().toString().trim();
            }
            if (!number.isEmpty()) {
                dial(number, number);
            }
        });
    }

    private void dial(String name, String number) {
        if (number == null || number.trim().isEmpty()) return;
        Intent intent = new Intent(this, InCallActivity.class);
        intent.putExtra("name", name);
        intent.putExtra("number", number);
        startActivity(intent);
    }

    private void openSms(String number) {
        if (number == null || number.trim().isEmpty()) return;
        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("smsto:" + number));
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRecentCalls();
    }
}