package com.cusit.ssosmartschedule.core;

import android.content.Context;
import android.content.SharedPreferences;

import com.cusit.ssosmartschedule.data.entity.User;

/** Manages active session with in-memory process persistence so app requires login on fresh start. */
public class SessionManager {

    private static final String PREFS = "session";
    private static final String KEY_ID = "user_id";
    private static final String KEY_NAME = "full_name";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_ROLE = "role";

    private static boolean isSessionActiveInMemory = false;

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public void save(User user) {
        isSessionActiveInMemory = true;
        prefs.edit()
                .putLong(KEY_ID, user.id)
                .putString(KEY_NAME, user.fullName)
                .putString(KEY_EMAIL, user.email)
                .putString(KEY_ROLE, user.role)
                .apply();
    }

    public boolean isLoggedIn() {
        return isSessionActiveInMemory && prefs.getLong(KEY_ID, -1) > 0;
    }

    public long getUserId() {
        return prefs.getLong(KEY_ID, -1);
    }

    public String getFullName() {
        return prefs.getString(KEY_NAME, "");
    }

    public String getEmail() {
        return prefs.getString(KEY_EMAIL, "");
    }

    public String getRole() {
        return prefs.getString(KEY_ROLE, "");
    }

    public boolean isAdmin() {
        return User.ROLE_ADMIN.equals(getRole());
    }

    public void clear() {
        isSessionActiveInMemory = false;
        prefs.edit().clear().apply();
    }
}
