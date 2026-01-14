package com.example.sunfieldapp.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class TokenManager {
    private static final String PREF_NAME = "sunfield_token_prefs";
    private static final String KEY_ACCESS_TOKEN = "access_token";
    private static final String KEY_TOKEN_TYPE = "token_type";

    private final SharedPreferences pref;
    private final SharedPreferences.Editor editor;

    public TokenManager(Context context) {
        pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
    }

    public void saveToken(String token, String type) {
        editor.putString(KEY_ACCESS_TOKEN, token);
        editor.putString(KEY_TOKEN_TYPE, type);
        editor.apply();
    }

    public String getToken() {
        return pref.getString(KEY_ACCESS_TOKEN, null);
    }

    public String getTokenType() {
        return pref.getString(KEY_TOKEN_TYPE, null);
    }

    public void clearToken() {
        editor.remove(KEY_ACCESS_TOKEN);
        editor.remove(KEY_TOKEN_TYPE);
        editor.apply();
    }

    public boolean isLoggedIn() {
        return getToken() != null;
    }
}
