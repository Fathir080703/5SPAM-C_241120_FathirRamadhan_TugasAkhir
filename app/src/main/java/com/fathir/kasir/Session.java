package com.fathir.kasir;

import android.content.Context;
import android.content.SharedPreferences;

/** Status login disimpan di SharedPreferences. */
public class Session {
    private static final String PREF = "session";
    private final SharedPreferences sp;

    public Session(Context c) { sp = c.getSharedPreferences(PREF, Context.MODE_PRIVATE); }

    public void login(long userId, String username) {
        sp.edit().putBoolean("logged_in", true).putLong("user_id", userId)
                .putString("username", username).apply();
    }
    public void logout() { sp.edit().clear().apply(); }
    public boolean isLoggedIn() { return sp.getBoolean("logged_in", false); }
    public long userId() { return sp.getLong("user_id", -1); }
    public String username() { return sp.getString("username", ""); }
}
