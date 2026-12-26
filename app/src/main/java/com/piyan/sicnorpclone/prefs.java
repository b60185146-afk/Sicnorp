package com.piyan.sicnorpclone;

import android.content.Context;
import android.content.SharedPreferences;

public class Prefs {
    private static final String FILE = "sicnorp_prefs";
    private final SharedPreferences sp;

    public Prefs(Context ctx) {
        sp = ctx.getApplicationContext().getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public String getNumber() {
        return sp.getString("number", "");
    }

    public void setNumber(String n) {
        sp.edit().putString("number", n).apply();
    }

    public int getDelaySeconds() {
        return sp.getInt("delay", 30);
    }

    public void setDelaySeconds(int s) {
        sp.edit().putInt("delay", s).apply();
    }

    public boolean isEnabled() {
        return sp.getBoolean("enabled", true);
    }

    public void setEnabled(boolean b) {
        sp.edit().putBoolean("enabled", b).apply();
    }
}