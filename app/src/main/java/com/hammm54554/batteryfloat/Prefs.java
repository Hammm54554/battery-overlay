package com.hammm54554.batteryfloat;

import android.content.Context;
import android.content.SharedPreferences;

final class Prefs {
    private static final String NAME = "battery_float";

    private Prefs() {}

    private static SharedPreferences sp(Context c) {
        return c.getSharedPreferences(NAME, Context.MODE_PRIVATE);
    }

    static boolean enabled(Context c) {
        return sp(c).getBoolean("enabled", false);
    }

    static void setEnabled(Context c, boolean v) {
        sp(c).edit().putBoolean("enabled", v).apply();
    }

    static int x(Context c) {
        return sp(c).getInt("x", Integer.MIN_VALUE);
    }

    static int y(Context c) {
        return sp(c).getInt("y", Integer.MIN_VALUE);
    }

    static void setPos(Context c, int x, int y) {
        sp(c).edit().putInt("x", x).putInt("y", y).apply();
    }
}
