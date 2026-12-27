package com.piyan.sicnorpclone;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class HistoryActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        LinearLayout container = findViewById(R.id.historyContainer);

        addRow(container, "John Pork", "2125550147", "2:36 PM", R.drawable.ic_arrow_neutral, false);
        addRow(container, "Mom", "2125550123", "2:22 PM", R.drawable.ic_arrow_in, false);
        addRow(container, "Boss", "2125550188", "1:54 PM", R.drawable.ic_arrow_out, false);
        addRow(container, "John Pork (2)", "2125550147", "1:21 PM", R.drawable.ic_arrow_in, false);
        addRow(container, "Dentist", "2125550102", "12:26 PM", R.drawable.ic_arrow_missed, true);
        addRow(container, "Pizza Guy", "2125550166", "11:26 AM", R.drawable.ic_arrow_in, false);
        addRow(container, "Grandma", "2125550131", "10:16 AM", R.drawable.ic_arrow_out, false);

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
    }

    private void hideRow(int id) {
        View row = findViewById(id);
        if (row != null) {
            row.setVisibility(View.GONE);
        }
    }

    private void addRow(LinearLayout container, String name, String number,
                        String time, int arrowRes, boolean missed) {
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
        Intent intent = new Intent(Intent.ACTION_DIAL);
        intent.setData(Uri.parse("tel:" + Uri.encode(target)));
        startActivity(intent);
    }

    private void openSms(String target) {
        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("smsto:" + target));
        startActivity(intent);
    }
}