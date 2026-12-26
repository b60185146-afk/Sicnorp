package com.piyan.sicnorpclone;

import android.app.Fragment;
import android.app.FragmentManager;
import android.app.FragmentTransaction;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.app.Activity;

public class MainActivity extends Activity {

    private TextView navDial, navContacts, navSettings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        navDial = findViewById(R.id.navDial);
        navContacts = findViewById(R.id.navContacts);
        navSettings = findViewById(R.id.navSettings);

        navDial.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) { showTab(0); }
        });
        navContacts.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) { showTab(1); }
        });
        navSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) { showTab(2); }
        });

        showTab(0);
    }

    private void showTab(int index) {
        Fragment fragment;
        if (index == 0) fragment = new DialFragment();
        else if (index == 1) fragment = new ContactsFragment();
        else fragment = new SettingsFragment();

        FragmentManager fm = getFragmentManager();
        FragmentTransaction ft = fm.beginTransaction();
        ft.replace(R.id.fragmentContainer, fragment);
        ft.commit();

        navDial.setTextColor(index == 0 ? 0xFF25D366 : 0xFF8A9A94);
        navContacts.setTextColor(index == 1 ? 0xFF25D366 : 0xFF8A9A94);
        navSettings.setTextColor(index == 2 ? 0xFF25D366 : 0xFF8A9A94);
    }
}