package com.piyan.sicnorpclone;

import android.app.Fragment;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

public class DialFragment extends Fragment {

    private TextView numberDisplay;
    private StringBuilder number = new StringBuilder();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_dial, container, false);

        numberDisplay = v.findViewById(R.id.numberDisplay);

        int[] ids = {R.id.key1, R.id.key2, R.id.key3, R.id.key4, R.id.key5,
                     R.id.key6, R.id.key7, R.id.key8, R.id.key9,
                     R.id.keyStar, R.id.key0, R.id.keyHash};

        String[] vals = {"1","2","3","4","5","6","7","8","9","*","0","#"};

        for (int i = 0; i < ids.length; i++) {
            final String val = vals[i];
            Button b = v.findViewById(ids[i]);
            b.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    number.append(val);
                    numberDisplay.setText(number.toString());
                }
            });
        }

        v.findViewById(R.id.keyDelete).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (number.length() > 0) {
                    number.deleteCharAt(number.length() - 1);
                    numberDisplay.setText(number.toString());
                }
            }
        });

        v.findViewById(R.id.keyCall).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (number.length() > 0) {
                    Intent i = new Intent(Intent.ACTION_CALL, Uri.parse("tel:" + number.toString()));
                    startActivity(i);
                }
            }
        });

        return v;
    }
}