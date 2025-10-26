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

    public boolean isLoggedIn() {
        return preferences.getBoolean(KEY_IS_LOGGED_IN, false);
    }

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

    public long getUserId() {
        return preferences.getLong(KEY_USER_ID, -1);
    }

    public void updateUserSession(User user) {
        editor.putString(KEY_USER_NAME, user.getName());
        editor.putString(KEY_USER_EMAIL, user.getEmail());
        editor.putString(KEY_USER_PHONE, user.getPhone());
        editor.putString(KEY_USER_USERNAME, user.getUsername());
        editor.putString(KEY_USER_ABOUT, user.getAbout());
        editor.putString(KEY_USER_PROFILE_IMAGE, user.getProfileImage());
        editor.apply();
    }

    public void logoutUser() {
        editor.clear();
        editor.apply();
    }

    public boolean isRememberMeEnabled() {
        return preferences.getBoolean(KEY_REMEMBER_ME, false);
    }

    private static final String KEY_LAST_SEEN_PREFIX = "lastSeen_";
    private static final String KEY_IS_ONLINE_PREFIX = "isOnline_";

    public void setUserOnline(long userId) {
        long now = System.currentTimeMillis();
        editor.putBoolean(KEY_IS_ONLINE_PREFIX + userId, true);
        editor.putLong(KEY_LAST_SEEN_PREFIX + userId, now);
        editor.apply();
    }

    public void setUserOffline(long userId) {
        long now = System.currentTimeMillis();
        editor.putBoolean(KEY_IS_ONLINE_PREFIX + userId, false);
        editor.putLong(KEY_LAST_SEEN_PREFIX + userId, now);
        editor.apply();
    }

    public void touchUser(long userId) {
        editor.putLong(KEY_LAST_SEEN_PREFIX + userId, System.currentTimeMillis());
        editor.apply();
    }

    public long getLastSeen(long userId) {
        return preferences.getLong(KEY_LAST_SEEN_PREFIX + userId, -1L);
    }

    public boolean isUserOnline(long userId, long timeoutMillis) {
        boolean explicit = preferences.getBoolean(KEY_IS_ONLINE_PREFIX + userId, false);
        long last = getLastSeen(userId);
        if (!explicit || last <= 0) return false;
        return (System.currentTimeMillis() - last) <= timeoutMillis;
    }

    public String formatLastSeen(long userId) {
        long last = getLastSeen(userId);
        if (last <= 0) return "never";
        long delta = Math.max(0, System.currentTimeMillis() - last);
        long sec = delta / 1000;
        long min = sec / 60;
        long hr = min / 60;
        long day = hr / 24;
        if (sec < 60) return "just now";
        if (min < 60) return min + " min ago";
        if (hr < 24) return hr + " hr ago";
        return day + " d ago";
    }

}