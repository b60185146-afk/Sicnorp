package com.piyan.sicnorpclone;

import android.app.Fragment;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class SettingsFragment extends Fragment {

    private EditText numberInput, delayInput;
    private SharedPreferences prefs;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_settings, container, false);

        prefs = getActivity().getSharedPreferences("sicnorp", Context.MODE_PRIVATE);

        numberInput = v.findViewById(R.id.settingsNumber);
        delayInput = v.findViewById(R.id.settingsDelay);
        Button save = v.findViewById(R.id.settingsSave);
        Button notif = v.findViewById(R.id.settingsNotif);

        numberInput.setText(prefs.getString("recall_number", ""));
        delayInput.setText(String.valueOf(prefs.getInt("recall_delay", 30)));

        save.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String num = numberInput.getText().toString().trim();
                int delay = 30;
                try { delay = Integer.parseInt(delayInput.getText().toString().trim()); } catch (Exception e) {}
                prefs.edit()
                        .putString("recall_number", num)
                        .putInt("recall_delay", delay)
                        .apply();
                Toast.makeText(getActivity(), "Kaydedildi", Toast.LENGTH_SHORT).show();
            }
        });

        notif.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS);
                startActivity(i);
            }
        });

        return v;
    }
}