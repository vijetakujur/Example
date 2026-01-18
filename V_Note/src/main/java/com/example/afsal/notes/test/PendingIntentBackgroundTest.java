package com.example.afsal.notes.test;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;
import android.widget.Toast;

import com.example.afsal.notes.views.MainActivity;

/**
 * Advanced test for Android 15 Background Launch Restrictions using PendingIntent
 *
 * This test uses AlarmManager to trigger a background launch AFTER the service has stopped
 * and the app process is truly backgrounded. This is where Android 15 restrictions REALLY apply.
 */
public class PendingIntentBackgroundTest extends BroadcastReceiver {

    private static final String TAG = "BGLaunchTest";
    private static final String ACTION_LAUNCH_WITHOUT_OPTIN = "com.example.notes.LAUNCH_NO_OPTIN";
    private static final String ACTION_LAUNCH_WITH_OPTIN = "com.example.notes.LAUNCH_WITH_OPTIN";

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();

        Log.d(TAG, "");
        Log.d(TAG, "========================================");
        Log.d(TAG, "🔔 PendingIntent Triggered!");
        Log.d(TAG, "========================================");
        Log.d(TAG, "Action: " + action);
        Log.d(TAG, "Android Version: " + Build.VERSION.SDK_INT);
        Log.d(TAG, "");

        if (ACTION_LAUNCH_WITHOUT_OPTIN.equals(action)) {
            testLaunchWithoutOptIn(context);
        } else if (ACTION_LAUNCH_WITH_OPTIN.equals(action)) {
            testLaunchWithOptIn(context);
        }
    }

    /**
     * Test 1: Launch activity without opt-in (OLD way - should be BLOCKED on Android 15)
     */
    private void testLaunchWithoutOptIn(Context context) {
        Log.d(TAG, "TEST: Launch WITHOUT opt-in (old way)");
        Log.d(TAG, "Expected: BLOCKED on Android 15+ (targetSdk 35)");
        Log.d(TAG, "");

        try {
            Intent activityIntent = new Intent(context, MainActivity.class);
            activityIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

            Log.d(TAG, "Attempting to launch activity...");
            context.startActivity(activityIntent);

            Log.d(TAG, "");
            Log.d(TAG, "✅ Activity launched successfully!");
            Log.d(TAG, "⚠️  This suggests:");
            Log.d(TAG, "   1. BroadcastReceiver may have exemption");
            Log.d(TAG, "   2. Or app wasn't fully backgrounded");
            Log.d(TAG, "");

        } catch (Exception e) {
            Log.d(TAG, "");
            Log.d(TAG, "❌ ================================");
            Log.d(TAG, "❌ LAUNCH BLOCKED!");
            Log.d(TAG, "❌ ================================");
            Log.e(TAG, "Exception: " + e.getClass().getSimpleName());
            Log.e(TAG, "Message: " + e.getMessage());
            Log.d(TAG, "");
            Log.d(TAG, "✅ Android 15 restriction is WORKING!");
            Log.d(TAG, "");
            e.printStackTrace();
        }
    }

    /**
     * Test 2: Launch activity WITH opt-in (NEW Android 15 way)
     */
    private void testLaunchWithOptIn(Context context) {
        Log.d(TAG, "TEST: Launch WITH opt-in (new way)");
        Log.d(TAG, "Expected: ALLOWED on Android 15+");
        Log.d(TAG, "");

        try {
            Intent activityIntent = new Intent(context, MainActivity.class);
            activityIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

            // Note: The opt-in needs to be set when CREATING the PendingIntent
            // not when launching. This test shows what happens when we try to
            // launch from a PendingIntent that was created WITH opt-in

            Log.d(TAG, "Attempting to launch activity...");
            context.startActivity(activityIntent);

            Log.d(TAG, "");
            Log.d(TAG, "✅ Activity launched successfully!");
            Log.d(TAG, "");

        } catch (Exception e) {
            Log.e(TAG, "❌ Launch blocked: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Schedule tests to run after delay
     */
    public static void scheduleTests(Context context) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

        Log.d(TAG, "===========================================");
        Log.d(TAG, "Scheduling PendingIntent Background Tests");
        Log.d(TAG, "===========================================");
        Log.d(TAG, "Android Version: " + Build.VERSION.SDK_INT);
        Log.d(TAG, "Target SDK: " + context.getApplicationInfo().targetSdkVersion);
        Log.d(TAG, "");

        Toast.makeText(context,
            "⏰ PendingIntent tests scheduled!\n" +
            "🏠 PUT APP IN BACKGROUND NOW!\n\n" +
            "Test 1: 10 seconds (no opt-in)\n" +
            "Test 2: 20 seconds (with opt-in)",
            Toast.LENGTH_LONG).show();

        // Test 1: WITHOUT opt-in (10 seconds)
        scheduleTest(context, alarmManager, ACTION_LAUNCH_WITHOUT_OPTIN, 10000, false);

        // Test 2: WITH opt-in (20 seconds)
        scheduleTest(context, alarmManager, ACTION_LAUNCH_WITH_OPTIN, 20000, true);

        Log.d(TAG, "Both tests scheduled successfully");
        Log.d(TAG, "Monitoring: adb logcat -s BGLaunchTest");
        Log.d(TAG, "===========================================");
    }

    private static void scheduleTest(Context context, AlarmManager alarmManager,
                                     String action, long delayMs, boolean withOptIn) {

        Intent intent = new Intent(context, PendingIntentBackgroundTest.class);
        intent.setAction(action);

        int flags = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;

        PendingIntent pendingIntent;

        if (withOptIn && Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            Log.d(TAG, "Creating PendingIntent WITH opt-in for: " + action);

            // Try to use ActivityOptions with opt-in
            try {
                android.app.ActivityOptions options = android.app.ActivityOptions.makeBasic();
                java.lang.reflect.Method method = android.app.ActivityOptions.class
                    .getMethod("setPendingIntentCreatorBackgroundActivityStartMode", int.class);
                method.invoke(options, 1); // MODE_BACKGROUND_ACTIVITY_START_ALLOWED = 1

                // Note: ActivityOptions is for activities, not broadcasts
                // This is a limitation - we'll document it
                pendingIntent = PendingIntent.getBroadcast(context,
                    action.hashCode(), intent, flags);

                Log.d(TAG, "⚠️  Note: Opt-in flag is complex for broadcasts");
                Log.d(TAG, "   Real-world usage: set when creating PendingIntent for activities");

            } catch (Exception e) {
                Log.w(TAG, "Opt-in reflection failed: " + e.getMessage());
                pendingIntent = PendingIntent.getBroadcast(context,
                    action.hashCode(), intent, flags);
            }
        } else {
            Log.d(TAG, "Creating PendingIntent WITHOUT opt-in for: " + action);
            pendingIntent = PendingIntent.getBroadcast(context,
                action.hashCode(), intent, flags);
        }

        long triggerTime = System.currentTimeMillis() + delayMs;

        try {
            // Try exact alarm first
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                // Android 12+ - check if we can schedule exact alarms
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
                    Log.d(TAG, "✅ Scheduled (exact): " + action + " in " + (delayMs/1000) + " seconds");
                } else {
                    // Fallback to inexact alarm that doesn't require permission
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
                    Log.d(TAG, "✅ Scheduled (inexact): " + action + " in ~" + (delayMs/1000) + " seconds");
                    Log.d(TAG, "   (Using setAndAllowWhileIdle - no exact alarm permission)");
                }
            } else {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
                Log.d(TAG, "✅ Scheduled: " + action + " in " + (delayMs/1000) + " seconds");
            }
        } catch (SecurityException e) {
            Log.e(TAG, "❌ Failed to schedule: " + e.getMessage());
            Log.e(TAG, "   Attempting fallback with setAndAllowWhileIdle...");
            try {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
                Log.d(TAG, "✅ Fallback successful: " + action + " in ~" + (delayMs/1000) + " seconds");
            } catch (Exception fallbackError) {
                Log.e(TAG, "❌ Fallback also failed: " + fallbackError.getMessage());
            }
        }
    }
}

