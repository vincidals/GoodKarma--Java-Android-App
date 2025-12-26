package com.example.goodkarma.utils;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.HashMap;

public class PrefManager {
    private static final String PREF_NAME = "UserPref";
    private static final String KEY_NAME = "name";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_MOBILE = "mobile";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";

    private final SharedPreferences sharedPreferences;
    private final SharedPreferences.Editor editor;

    public PrefManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();
    }

    // Save user details safely
    public void saveUser(HashMap<String, Object> user) {
        editor.putString(KEY_NAME, safeToString(user.get("name")));
        editor.putString(KEY_EMAIL, safeToString(user.get("email")));
        editor.putString(KEY_MOBILE, safeToString(user.get("mobile")));
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.apply();
    }

    // Get user details
    public HashMap<String, String> getUser() {
        HashMap<String, String> user = new HashMap<>();
        user.put("name", sharedPreferences.getString(KEY_NAME, ""));
        user.put("email", sharedPreferences.getString(KEY_EMAIL, ""));
        user.put("mobile", sharedPreferences.getString(KEY_MOBILE, ""));
        return user;
    }

    //
    public boolean isLoggedIn() {
        return sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    // Logout user properly
    public void logoutUser() {
        editor.putBoolean(KEY_IS_LOGGED_IN, false);
        editor.clear();
        editor.apply();
    }

    // Helper method to safely convert objects to strings
    private String safeToString(Object obj) {
        return obj != null ? obj.toString() : "";
    }
}
