package com.example.afsal.notes.kiosk;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.HashSet;
import java.util.Set;

/**
 * Manages preferences for kiosk mode including admin credentials and allowed apps
 */
public class KioskPreferences {
    private static final String PREFS_NAME = "kiosk_prefs";
    private static final String KEY_ADMIN_PASSWORD = "admin_password";
    private static final String KEY_ALLOWED_APPS = "allowed_apps";
    private static final String KEY_IS_GUEST_MODE = "is_guest_mode";
    private static final String KEY_FIRST_LAUNCH = "first_launch";
    private static final String DEFAULT_ADMIN_PASSWORD = "admin123";

    private SharedPreferences prefs;

    public KioskPreferences(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        
        // Set default admin password on first launch
        if (isFirstLaunch()) {
            setAdminPassword(DEFAULT_ADMIN_PASSWORD);
            setFirstLaunch(false);
        }
    }

    public void setAdminPassword(String password) {
        prefs.edit().putString(KEY_ADMIN_PASSWORD, password).apply();
    }

    public boolean verifyAdminPassword(String password) {
        String storedPassword = prefs.getString(KEY_ADMIN_PASSWORD, DEFAULT_ADMIN_PASSWORD);
        return storedPassword.equals(password);
    }

    public void setAllowedApps(Set<String> packageNames) {
        prefs.edit().putStringSet(KEY_ALLOWED_APPS, packageNames).apply();
    }

    public Set<String> getAllowedApps() {
        return prefs.getStringSet(KEY_ALLOWED_APPS, new HashSet<String>());
    }

    public void setGuestMode(boolean isGuest) {
        prefs.edit().putBoolean(KEY_IS_GUEST_MODE, isGuest).apply();
    }

    public boolean isGuestMode() {
        return prefs.getBoolean(KEY_IS_GUEST_MODE, false);
    }

    private boolean isFirstLaunch() {
        return prefs.getBoolean(KEY_FIRST_LAUNCH, true);
    }

    private void setFirstLaunch(boolean firstLaunch) {
        prefs.edit().putBoolean(KEY_FIRST_LAUNCH, firstLaunch).apply();
    }

    public String getAdminPassword() {
        return prefs.getString(KEY_ADMIN_PASSWORD, DEFAULT_ADMIN_PASSWORD);
    }
}
