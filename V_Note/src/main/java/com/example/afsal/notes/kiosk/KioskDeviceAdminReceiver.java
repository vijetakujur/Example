package com.example.afsal.notes.kiosk;

import android.app.admin.DeviceAdminReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import androidx.annotation.NonNull;

/**
 * Device Admin Receiver for Kiosk Mode (Device Owner)
 * 
 * This receiver is required for Device Owner mode, which provides
 * maximum security for kiosk deployments.
 * 
 * To set as device owner (requires factory reset device):
 * adb shell dpm set-device-owner com.example.afsal.notes/.kiosk.KioskDeviceAdminReceiver
 */
public class KioskDeviceAdminReceiver extends DeviceAdminReceiver {
    
    private static final String TAG = "KioskDeviceAdmin";

    @Override
    public void onEnabled(@NonNull Context context, @NonNull Intent intent) {
        super.onEnabled(context, intent);
        Log.d(TAG, "Device Admin enabled - Kiosk mode activated");
        
        // Auto-whitelist this package for lock task mode when admin is enabled
        try {
            ComponentName adminComponent = new ComponentName(context, KioskDeviceAdminReceiver.class);
            android.app.admin.DevicePolicyManager dpm = 
                (android.app.admin.DevicePolicyManager) context.getSystemService(Context.DEVICE_POLICY_SERVICE);
            if (dpm != null && dpm.isDeviceOwnerApp(context.getPackageName())) {
                String[] packages = {context.getPackageName()};
                dpm.setLockTaskPackages(adminComponent, packages);
                Log.d(TAG, "✓ Auto-whitelisted package for lock task mode: " + context.getPackageName());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error auto-whitelisting package for lock task", e);
        }
    }

    @Override
    public void onDisabled(@NonNull Context context, @NonNull Intent intent) {
        super.onDisabled(context, intent);
        Log.d(TAG, "Device Admin disabled - Kiosk mode deactivated");
    }

    @Override
    public void onLockTaskModeEntering(@NonNull Context context, @NonNull Intent intent, @NonNull String pkg) {
        super.onLockTaskModeEntering(context, intent, pkg);
        Log.d(TAG, "Lock Task Mode entering for package: " + pkg);
    }

    @Override
    public void onLockTaskModeExiting(@NonNull Context context, @NonNull Intent intent) {
        super.onLockTaskModeExiting(context, intent);
        Log.d(TAG, "Lock Task Mode exiting");
    }
}
