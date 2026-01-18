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
 * Test Android 15's PendingIntent Background Launch Blocking
 *
 * According to Android 15 documentation:
 * "Change PendingIntent creators to block background activity launches by default.
 *  This helps prevent apps from accidentally creating a PendingIntent that could
 *  be abused by malicious actors."
 *
 * This test creates a PendingIntent WITHOUT opt-in and tries to trigger it
 * from a background context to see if Android 15 blocks it.
 */
public class PendingIntentBlockingTest extends BroadcastReceiver {

    private static final String TAG = "BGLaunchTest";
    private static final String ACTION_TEST_PENDING_INTENT = "com.example.notes.TEST_PENDING_INTENT";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (!ACTION_TEST_PENDING_INTENT.equals(intent.getAction())) {
            return;
        }

        Log.d(TAG, "");
        Log.d(TAG, "╔════════════════════════════════════════════════════════╗");
        Log.d(TAG, "║  PendingIntent Blocking Test - Triggered             ║");
        Log.d(TAG, "╚════════════════════════════════════════════════════════╝");
        Log.d(TAG, "");
        Log.d(TAG, "🔔 BroadcastReceiver triggered from background");
        Log.d(TAG, "🎯 Android Version: " + Build.VERSION.SDK_INT);
        Log.d(TAG, "🎯 Target SDK: " + context.getApplicationInfo().targetSdkVersion);
        Log.d(TAG, "");

        // Now create a PendingIntent and try to use it
        testPendingIntentBlocking(context);
    }

    private void testPendingIntentBlocking(Context context) {
        Log.d(TAG, "════════════════════════════════════════════════════");
        Log.d(TAG, "TEST: PendingIntent WITHOUT opt-in (Android 15)");
        Log.d(TAG, "════════════════════════════════════════════════════");
        Log.d(TAG, "");
        Log.d(TAG, "Creating PendingIntent for activity launch...");
        Log.d(TAG, "⚠️  WITHOUT setPendingIntentCreatorBackgroundActivityStartMode");
        Log.d(TAG, "");

        try {
            Intent activityIntent = new Intent(context, MainActivity.class);
            activityIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

            // Create PendingIntent WITHOUT opt-in
            int flags = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
            PendingIntent pendingIntent = PendingIntent.getActivity(
                context, 88888, activityIntent, flags);

            Log.d(TAG, "✅ PendingIntent created successfully");
            Log.d(TAG, "");
            Log.d(TAG, "Now attempting to send() the PendingIntent...");
            Log.d(TAG, "This should be BLOCKED on Android 15 (targetSdk 35)");
            Log.d(TAG, "");

            // Try to send the PendingIntent
            pendingIntent.send();

            Log.d(TAG, "");
            Log.d(TAG, "════════════════════════════════════════════════════");
            Log.d(TAG, "❌ PendingIntent.send() succeeded");
            Log.d(TAG, "════════════════════════════════════════════════════");
            Log.d(TAG, "");
            Log.d(TAG, "The PendingIntent was sent successfully.");
            Log.d(TAG, "");
            Log.d(TAG, "Possible reasons:");
            Log.d(TAG, "1. BroadcastReceiver has exemption");
            Log.d(TAG, "2. AlarmManager context provides privileges");
            Log.d(TAG, "3. Android 15 allows this specific pattern");
            Log.d(TAG, "");

        } catch (PendingIntent.CanceledException e) {
            Log.e(TAG, "");
            Log.e(TAG, "❌ PendingIntent was canceled: " + e.getMessage());
            e.printStackTrace();

        } catch (SecurityException | IllegalStateException e) {
            Log.d(TAG, "");
            Log.d(TAG, "╔════════════════════════════════════════════════════════╗");
            Log.d(TAG, "║  ✅ RESTRICTION TRIGGERED!                            ║");
            Log.d(TAG, "╚════════════════════════════════════════════════════════╝");
            Log.d(TAG, "");
            Log.e(TAG, "🔴 EXCEPTION: " + e.getClass().getSimpleName());
            Log.e(TAG, "🔴 MESSAGE: " + e.getMessage());
            Log.d(TAG, "");
            Log.d(TAG, "Android 15 blocked the PendingIntent!");
            Log.d(TAG, "");
            e.printStackTrace();

        } catch (Exception e) {
            Log.e(TAG, "Unexpected exception: " + e.getClass().getName());
            Log.e(TAG, "Message: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Schedule test from foreground
     */
    public static void scheduleTest(Context context) {
        Log.d(TAG, "");
        Log.d(TAG, "╔════════════════════════════════════════════════════════╗");
        Log.d(TAG, "║  PendingIntent Blocking Test                         ║");
        Log.d(TAG, "╚════════════════════════════════════════════════════════╝");
        Log.d(TAG, "");
        Log.d(TAG, "This test will:");
        Log.d(TAG, "1. Schedule alarm for 5 seconds");
        Log.d(TAG, "2. App should be backgrounded by then");
        Log.d(TAG, "3. Create PendingIntent WITHOUT opt-in");
        Log.d(TAG, "4. Try to send() it");
        Log.d(TAG, "5. Should be BLOCKED per Android 15 docs");
        Log.d(TAG, "");

        Toast.makeText(context,
            "PendingIntent Block Test\n\n" +
            "Background the app NOW!\n" +
            "Test fires in 5 seconds\n\n" +
            "adb logcat -s BGLaunchTest",
            Toast.LENGTH_LONG).show();

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(context, PendingIntentBlockingTest.class);
        intent.setAction(ACTION_TEST_PENDING_INTENT);

        int flags = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
            context, 77777, intent, flags);

        long triggerTime = System.currentTimeMillis() + 5000;

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
                    Log.d(TAG, "✅ Test scheduled for 5 seconds");
                } else {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
                    Log.d(TAG, "✅ Test scheduled (inexact)");
                }
            } else {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
                Log.d(TAG, "✅ Test scheduled for 5 seconds");
            }

            Log.d(TAG, "");
            Log.d(TAG, "BACKGROUND THE APP NOW!");
            Log.d(TAG, "════════════════════════════════════════════════════");

        } catch (Exception e) {
            Log.e(TAG, "❌ Failed to schedule: " + e.getMessage());
        }
    }
}

