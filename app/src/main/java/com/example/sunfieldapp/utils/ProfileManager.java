package com.example.sunfieldapp.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.sunfieldapp.data.api.model.Profile;
import com.google.gson.Gson;

public class ProfileManager {
    private static final String PREF_NAME = "sunfield_profile_prefs";
    private static final String KEY_PROFILE = "user_profile";

    private static ProfileManager instance;
    private final SharedPreferences pref;
    private final SharedPreferences.Editor editor;
    private final Gson gson;

    private ProfileManager(Context context) {
        pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
        gson = new Gson();
    }

    public static synchronized ProfileManager getInstance(Context context) {
        if (instance == null) {
            instance = new ProfileManager(context.getApplicationContext());
        }
        return instance;
    }

    public void saveProfile(Profile profile) {
        String json = gson.toJson(profile);
        editor.putString(KEY_PROFILE, json);
        editor.apply();
    }

    public Profile getProfile() {
        String json = pref.getString(KEY_PROFILE, null);
        if (json == null) {
            return null;
        }
        return gson.fromJson(json, Profile.class);
    }

    public int getClientId() {
        Profile profile = getProfile();
        if (profile != null) {
            return profile.getClientId();
        }
        return -1;
    }

    public void clearProfile() {
        editor.remove(KEY_PROFILE);
        editor.apply();
    }
}
