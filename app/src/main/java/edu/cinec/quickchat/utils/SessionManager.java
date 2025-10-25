package edu.cinec.quickchat.utils;

import android.content.Context;
import android.content.SharedPreferences;

import edu.cinec.quickchat.models.User;

public class SessionManager {

    private static final String PREF_NAME = "QuickChatSession";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_USER_ID = "userId";
    private static final String KEY_USER_NAME = "userName";
    private static final String KEY_USER_EMAIL = "userEmail";
    private static final String KEY_USER_PHONE = "userPhone";
    private static final String KEY_USER_USERNAME = "userUsername";
    private static final String KEY_USER_ABOUT = "userAbout";
    private static final String KEY_USER_PROFILE_IMAGE = "userProfileImage";
    private static final String KEY_REMEMBER_ME = "rememberMe";

    private final SharedPreferences preferences;
    private final SharedPreferences.Editor editor;

    public SessionManager(Context context) {
        preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = preferences.edit();
    }

    // Create login session
    public void createLoginSession(User user, boolean rememberMe) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putLong(KEY_USER_ID, user.getId());
        editor.putString(KEY_USER_NAME, user.getName());
        editor.putString(KEY_USER_EMAIL, user.getEmail());
        editor.putString(KEY_USER_PHONE, user.getPhone());
        editor.putString(KEY_USER_USERNAME, user.getUsername());
        editor.putString(KEY_USER_ABOUT, user.getAbout());
        editor.putString(KEY_USER_PROFILE_IMAGE, user.getProfileImage());
        editor.putBoolean(KEY_REMEMBER_ME, rememberMe);
        editor.apply();
    }

    // Check if user is logged in
    public boolean isLoggedIn() {
        return preferences.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    // Get logged in user
    public User getLoggedInUser() {
        if (!isLoggedIn()) {
            return null;
        }

        User user = new User();
        user.setId(preferences.getLong(KEY_USER_ID, -1));
        user.setName(preferences.getString(KEY_USER_NAME, ""));
        user.setEmail(preferences.getString(KEY_USER_EMAIL, ""));
        user.setPhone(preferences.getString(KEY_USER_PHONE, ""));
        user.setUsername(preferences.getString(KEY_USER_USERNAME, ""));
        user.setAbout(preferences.getString(KEY_USER_ABOUT, ""));
        user.setProfileImage(preferences.getString(KEY_USER_PROFILE_IMAGE, ""));
        user.setLoggedIn(true);

        return user;
    }

    // Get user ID
    public long getUserId() {
        return preferences.getLong(KEY_USER_ID, -1);
    }

    // Update user session
    public void updateUserSession(User user) {
        editor.putString(KEY_USER_NAME, user.getName());
        editor.putString(KEY_USER_EMAIL, user.getEmail());
        editor.putString(KEY_USER_PHONE, user.getPhone());
        editor.putString(KEY_USER_USERNAME, user.getUsername());
        editor.putString(KEY_USER_ABOUT, user.getAbout());
        editor.putString(KEY_USER_PROFILE_IMAGE, user.getProfileImage());
        editor.apply();
    }

    // Logout user
    public void logoutUser() {
        editor.clear();
        editor.apply();
    }

    // Check if remember me is enabled
    public boolean isRememberMeEnabled() {
        return preferences.getBoolean(KEY_REMEMBER_ME, false);
    }
}