package com.piyan.sicnorpclone;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.CallLog;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    private static final int REQ_CALL_LOG = 1001;
    private LinearLayout container;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        container = findViewById(R.id.historyContainer);

        Button fab = findViewById(R.id.fabDialpad);
        if (fab != null) {
            fab.setOnClickListener(v -> finish());
        }

        View transitNow1 = findViewById(R.id.transitNow1);
        if (transitNow1 != null) {
            transitNow1.setOnClickListener(v -> dialNumber("2125550188"));
        }

        View transitNow2 = findViewById(R.id.transitNow2);
        if (transitNow2 != null) {
            transitNow2.setOnClickListener(v -> dialNumber("2125550102"));
        }

        View transitCancel1 = findViewById(R.id.transitCancel1);
        if (transitCancel1 != null) {
            transitCancel1.setOnClickListener(v -> hideRow(R.id.transitRow1));
        }

        View transitCancel2 = findViewById(R.id.transitCancel2);
        if (transitCancel2 != null) {
            transitCancel2.setOnClickListener(v -> hideRow(R.id.transitRow2));
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CALL_LOG)
                == PackageManager.PERMISSION_GRANTED) {
            loadCallLog();
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_CALL_LOG}, REQ_CALL_LOG);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_CALL_LOG) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                loadCallLog();
            } else {
                addRow("İzin verilmedi", "Arama kaydı için izin gerekli", "", R.drawable.ic_arrow_neutral, false);
            }
        }
    }

    private void loadCallLog() {
        container.removeAllViews();

        Cursor cursor = getContentResolver().query(
                CallLog.Calls.CONTENT_URI,
                new String[]{
                        CallLog.Calls.CACHED_NAME,
                        CallLog.Calls.NUMBER,
                        CallLog.Calls.TYPE,
                        CallLog.Calls.DATE
                },
                null, null,
                CallLog.Calls.DATE + " DESC");

        if (cursor == null) {
            return;
        }

        SimpleDateFormat sdf = new SimpleDateFormat("h:mm a", Locale.US);
        int count = 0;

        while (cursor.moveToNext() && count < 50) {
            String name = cursor.getString(cursor.getColumnIndexOrThrow(CallLog.Calls.CACHED_NAME));
            String number = cursor.getString(cursor.getColumnIndexOrThrow(CallLog.Calls.NUMBER));
            int type = cursor.getInt(cursor.getColumnIndexOrThrow(CallLog.Calls.TYPE));
            long date = cursor.getLong(cursor.getColumnIndexOrThrow(CallLog.Calls.DATE));

            if (name == null || name.trim().isEmpty()) {
                name = number;
            }
            if (number == null) {
                number = "";
            }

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

            addRow(name, number, sdf.format(new Date(date)), arrowRes, missed);
            count++;
        }

        cursor.close();

        if (count == 0) {
            addRow("Arama kaydı yok", "", "", R.drawable.ic_arrow_neutral, false);
        }
    }

    private void hideRow(int id) {
        View row = findViewById(id);
        if (row != null) {
            row.setVisibility(View.GONE);
        }
    }

    private void addRow(String name, String number, String time, int arrowRes, boolean missed) {
        View row = LayoutInflater.from(this).inflate(R.layout.row_history, container, false);

        TextView tvName = row.findViewById(R.id.rowName);
        TextView tvNumber = row.findViewById(R.id.rowNumber);
        TextView tvTime = row.findViewById(R.id.rowTime);
        ImageView ivArrow = row.findViewById(R.id.rowArrow);

        tvName.setText(name);
        tvNumber.setText(number);
        tvTime.setText(time);
        ivArrow.setImageResource(arrowRes);

        if (missed) {
            tvName.setTextColor(getResources().getColor(R.color.md_arrow_missed, getTheme()));
        }

        row.setOnClickListener(v -> dialNumber(number));

        ImageView msg = row.findViewById(R.id.rowMessage);
        if (msg != null) {
            msg.setOnClickListener(v -> openSms(number));
        }

        ImageView info = row.findViewById(R.id.rowInfo);
        if (info != null) {
            info.setOnClickListener(v -> dialNumber(number));
        }

        container.addView(row);
    }

    private void dialNumber(String target) {
        if (target == null || target.trim().isEmpty()) return;
        Intent intent = new Intent(Intent.ACTION_DIAL);
        intent.setData(Uri.parse("tel:" + Uri.encode(target)));
        startActivity(intent);
    }

    private void openSms(String target) {
        if (target == null || target.trim().isEmpty()) return;
        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("smsto:" + target));
        startActivity(intent);
    }
}