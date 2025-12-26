package com.example.goodkarma.utils;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashMap;

public class AdminPrefManager {
    private static final String PREF_NAME = "AdminPref";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_PASSWORD = "password";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";

    private final SharedPreferences sharedPreferences;
    private final SharedPreferences.Editor editor;

    public AdminPrefManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();
    }

    public void saveAdmin(HashMap<String, Object> admin) {
        if (editor != null) {
            editor.putString(KEY_USERNAME, safeToString(admin.get("username")));
            editor.putString(KEY_PASSWORD, safeToString(admin.get("password")));
            editor.putBoolean(KEY_IS_LOGGED_IN, true);
            editor.apply();
        }
    }

    public HashMap<String, String> getAdmin() {
        HashMap<String, String> admin = new HashMap<>();
        if (sharedPreferences != null) {
            admin.put("username", sharedPreferences.getString(KEY_USERNAME, ""));
            admin.put("password", sharedPreferences.getString(KEY_PASSWORD, ""));
        }
        return admin;
    }

    public boolean isLoggedIn() {
        return sharedPreferences != null && sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public void logoutAdmin() {
        if (editor != null) {
            editor.clear();
            editor.apply();
        }
    }

    private String safeToString(Object obj) {
        return obj != null ? obj.toString() : "";
    }
}