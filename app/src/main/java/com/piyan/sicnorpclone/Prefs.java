package com.piyan.sicnorpclone;

import android.content.Context;
import android.content.SharedPreferences;

public class Prefs {

    private static final String FILE = "sicnorp_prefs";
    private final SharedPreferences sp;

    public Prefs(Context ctx) {
        sp = ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public String getNumber() {
        return sp.getString("number", "");
    }

    public void setNumber(String number) {
        sp.edit().putString("number", number).apply();
    }

    public int getDelaySeconds() {
        return sp.getInt("delay", 30);
    }

    public void setDelaySeconds(int seconds) {
        sp.edit().putInt("delay", seconds).apply();
    }

    public boolean isEnabled() {
        return sp.getBoolean("enabled", true);
    }

    public void setEnabled(boolean v) {
        sp.edit().putBoolean("enabled", v).apply();
    }

    public String getTheme() {
        return sp.getString("theme", "dark");
    }

    public void setTheme(String theme) {
        sp.edit().putString("theme", theme).apply();
    }

    public int getFontSize() {
        return sp.getInt("font_size", 1);
    }

    public void setFontSize(int size) {
        sp.edit().putInt("font_size", size).apply();
    }

    public boolean isVibrate() {
        return sp.getBoolean("vibrate", true);
    }

    public void setVibrate(boolean v) {
        sp.edit().putBoolean("vibrate", v).apply();
    }

    public boolean isFullScreen() {
        return sp.getBoolean("full_screen", true);
    }

    public void setFullScreen(boolean v) {
        sp.edit().putBoolean("full_screen", v).apply();
    }
}