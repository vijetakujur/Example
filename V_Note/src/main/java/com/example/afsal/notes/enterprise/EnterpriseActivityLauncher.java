package com.example.afsal.notes.enterprise;

import android.app.ActivityOptions;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.provider.Settings;
import android.util.Log;
import androidx.core.app.NotificationCompat;

/**
 * Enterprise Activity Launcher - Handles Background Activity Launches for Enterprise Apps
 *
 * This class provides multiple strategies to launch activities from background
 * in enterprise scenarios where user interaction is not possible.
 *
 * Strategies (in order of preference):
 * 1. Device Owner mode (if available)
 * 2. SYSTEM_ALERT_WINDOW permission
 * 3. Foreground service context
 * 4. PendingIntent with Android 15 opt-in
 *
 * Usage:
 *   EnterpriseActivityLauncher.launchActivity(context, MainActivity.class, data);
 */
public class EnterpriseActivityLauncher {

    private static final String TAG = "EnterpriseActivity";
    private static final int REQUEST_CODE_OVERLAY = 5000;

    /**
     * Main entry point - Automatically chooses best strategy
     */
    public static boolean launchActivity(Context context,
                                        Class<?> targetActivity,
                                        Bundle extras) {

        Log.d(TAG, "=== Enterprise Activity Launch Requested ===");
        Log.d(TAG, "Target: " + targetActivity.getSimpleName());
        Log.d(TAG, "Android Version: " + Build.VERSION.SDK_INT);

        // Strategy 1: Check if Device Owner (best option)
        if (isDeviceOwnerMode(context)) {
            Log.d(TAG, "Strategy: Device Owner mode");
            return launchWithDeviceOwner(context, targetActivity, extras);
        }

        // Strategy 2: Check for SYSTEM_ALERT_WINDOW permission
        if (hasOverlayPermission(context)) {
            Log.d(TAG, "Strategy: SYSTEM_ALERT_WINDOW permission");
            return launchWithOverlayPermission(context, targetActivity, extras);
        }

        // Strategy 3: Try with PendingIntent + Android 15 opt-in
        Log.d(TAG, "Strategy: PendingIntent with opt-in");
        return launchWithPendingIntent(context, targetActivity, extras);
    }

    /**
     * Strategy 1: Device Owner Mode
     * Most reliable - bypasses all restrictions
     */
    private static boolean launchWithDeviceOwner(Context context,
                                                 Class<?> targetActivity,
                                                 Bundle extras) {
        try {
            Intent intent = new Intent(context, targetActivity);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);

            if (extras != null) {
                intent.putExtras(extras);
            }

            // With Device Owner, this works from any context!
            context.startActivity(intent);

            Log.d(TAG, "✅ SUCCESS: Launched via Device Owner mode");
            return true;

        } catch (Exception e) {
            Log.e(TAG, "❌ FAILED: Device Owner launch failed: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Strategy 2: SYSTEM_ALERT_WINDOW Permission
     * Very reliable - explicit exemption from restrictions
     */
    private static boolean launchWithOverlayPermission(Context context,
                                                       Class<?> targetActivity,
                                                       Bundle extras) {
        try {
            Intent intent = new Intent(context, targetActivity);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);

            if (extras != null) {
                intent.putExtras(extras);
            }

            // Overlay permission exempts from background launch restriction
            context.startActivity(intent);

            Log.d(TAG, "✅ SUCCESS: Launched with overlay permission");
            return true;

        } catch (Exception e) {
            Log.e(TAG, "❌ FAILED: Overlay permission launch failed: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Strategy 3: PendingIntent with Android 15 Opt-in
     * Works on Android 15+ with explicit opt-in flag
     */
    private static boolean launchWithPendingIntent(Context context,
                                                   Class<?> targetActivity,
                                                   Bundle extras) {
        try {
            Intent intent = new Intent(context, targetActivity);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

            if (extras != null) {
                intent.putExtras(extras);
            }

            PendingIntent pendingIntent = createEnterprisePendingIntent(context, intent);
            pendingIntent.send();

            Log.d(TAG, "✅ SUCCESS: Launched via PendingIntent");
            return true;

        } catch (Exception e) {
            Log.e(TAG, "❌ FAILED: PendingIntent launch failed: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Create PendingIntent with Android 15 opt-in flag
     */
    private static PendingIntent createEnterprisePendingIntent(Context context, Intent intent) {
        int flags = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;

        // Android 15+: Add explicit opt-in for background launch
        if (Build.VERSION.SDK_INT >= 35) {
            try {
                ActivityOptions options = ActivityOptions.makeBasic();
                options.setPendingIntentCreatorBackgroundActivityStartMode(
                    ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED
                );

                return PendingIntent.getActivity(
                    context, 0, intent, flags, options.toBundle()
                );

            } catch (Exception e) {
                Log.w(TAG, "Failed to set opt-in flag, using fallback");
            }
        }

        return PendingIntent.getActivity(context, 0, intent, flags);
    }

    /**
     * Check if app is Device Owner
     */
    public static boolean isDeviceOwnerMode(Context context) {
        try {
            DevicePolicyManager dpm =
                (DevicePolicyManager) context.getSystemService(Context.DEVICE_POLICY_SERVICE);

            if (dpm != null) {
                return dpm.isDeviceOwnerApp(context.getPackageName());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error checking Device Owner status: " + e.getMessage());
        }

        return false;
    }

    /**
     * Check if SYSTEM_ALERT_WINDOW permission is granted
     */
    public static boolean hasOverlayPermission(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            return Settings.canDrawOverlays(context);
        }
        return true; // Not required on older versions
    }

    /**
     * Request SYSTEM_ALERT_WINDOW permission (for enterprise setup)
     */
    public static void requestOverlayPermissionForEnterprise(android.app.Activity activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!Settings.canDrawOverlays(activity)) {
                Log.d(TAG, "Requesting SYSTEM_ALERT_WINDOW permission for enterprise");

                Intent intent = new Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + activity.getPackageName())
                );
                activity.startActivityForResult(intent, REQUEST_CODE_OVERLAY);
            } else {
                Log.d(TAG, "SYSTEM_ALERT_WINDOW permission already granted");
            }
        }
    }

    /**
     * Get current launch capability status
     */
    public static String getLaunchCapabilityStatus(Context context) {
        StringBuilder status = new StringBuilder();
        status.append("=== Enterprise Launch Capability ===\n");

        // Check Device Owner
        boolean isDeviceOwner = isDeviceOwnerMode(context);
        status.append("Device Owner: ").append(isDeviceOwner ? "✅ YES" : "❌ NO").append("\n");

        // Check Overlay Permission
        boolean hasOverlay = hasOverlayPermission(context);
        status.append("Overlay Permission: ").append(hasOverlay ? "✅ YES" : "❌ NO").append("\n");

        // Overall capability
        if (isDeviceOwner) {
            status.append("\nStatus: ✅ FULL CAPABILITY (Device Owner)\n");
            status.append("Can launch activities from background anytime.");
        } else if (hasOverlay) {
            status.append("\nStatus: ✅ HIGH CAPABILITY (Overlay Permission)\n");
            status.append("Can launch activities from background.");
        } else {
            status.append("\nStatus: ⚠️ LIMITED CAPABILITY\n");
            status.append("May face restrictions on Android 15+.\n");
            status.append("Recommend: Grant SYSTEM_ALERT_WINDOW permission.");
        }

        return status.toString();
    }

    /**
     * Enterprise setup helper - guides through permission setup
     */
    public static void performEnterpriseSetup(android.app.Activity activity) {
        Log.d(TAG, "Starting enterprise setup...");

        // Check current status
        if (isDeviceOwnerMode(activity)) {
            Log.d(TAG, "Already in Device Owner mode - no setup needed");
            return;
        }

        if (hasOverlayPermission(activity)) {
            Log.d(TAG, "Overlay permission already granted - setup complete");
            return;
        }

        // Need to request overlay permission
        Log.d(TAG, "Requesting overlay permission for enterprise use");
        requestOverlayPermissionForEnterprise(activity);
    }
}

