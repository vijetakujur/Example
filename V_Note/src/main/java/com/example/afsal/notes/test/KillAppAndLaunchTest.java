package com.example.afsal.notes.test;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Process;
import android.util.Log;
import android.widget.Toast;

import com.example.afsal.notes.views.MainActivity;

/**
 * EXTREME TEST: Kill app then try to launch
 *
 * This is the MOST AGGRESSIVE test to trigger Android 15's restriction.
 *
 * Strategy:
 * 1. Schedule alarm to fire in 10 seconds
 * 2. Kill the app process immediately
 * 3. Alarm fires from DEAD app state
 * 4. Try to launch activity (should DEFINITELY fail)
 *
 * This simulates:
 * - App completely dead/backgrounded
 * - No foreground context whatsoever
 * - Pure background launch attempt
 *
 * Expected: BackgroundActivityStartedException on Android 15
 */
public class KillAppAndLaunchTest extends BroadcastReceiver {

    private static final String TAG = "BGLaunchTest";
    private static final String ACTION_LAUNCH_FROM_DEAD = "com.example.notes.LAUNCH_FROM_DEAD_APP";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (!ACTION_LAUNCH_FROM_DEAD.equals(intent.getAction())) {
            return;
        }

        Log.d(TAG, "");
        Log.d(TAG, "╔════════════════════════════════════════════════════════╗");
        Log.d(TAG, "║  EXTREME TEST: Launch from DEAD app state            ║");
        Log.d(TAG, "╚════════════════════════════════════════════════════════╝");
        Log.d(TAG, "");
        Log.d(TAG, "🔔 Alarm triggered!");
        Log.d(TAG, "📱 App was KILLED - this is a fresh process start");
        Log.d(TAG, "🎯 Android Version: " + Build.VERSION.SDK_INT);
        Log.d(TAG, "🎯 Target SDK: " + context.getApplicationInfo().targetSdkVersion);
        Log.d(TAG, "");
        Log.d(TAG, "Attempting to launch activity from DEAD app state...");
        Log.d(TAG, "This should be BLOCKED on Android 15!");
        Log.d(TAG, "");

        try {
            Intent activityIntent = new Intent(context, MainActivity.class);
            activityIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            activityIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);

            Log.d(TAG, "🚀 Calling startActivity()...");
            context.startActivity(activityIntent);

            Log.d(TAG, "");
            Log.d(TAG, "════════════════════════════════════════════════════");
            Log.d(TAG, "❌ RESTRICTION NOT TRIGGERED");
            Log.d(TAG, "════════════════════════════════════════════════════");
            Log.d(TAG, "Activity launched successfully from dead app state!");
            Log.d(TAG, "");
            Log.d(TAG, "This suggests:");
            Log.d(TAG, "1. AlarmManager has exemption for scheduled alarms");
            Log.d(TAG, "2. System considers this 'user-initiated'");
            Log.d(TAG, "3. BroadcastReceiver from alarm has special privileges");
            Log.d(TAG, "");

        } catch (SecurityException | IllegalStateException e) {
            Log.d(TAG, "");
            Log.d(TAG, "╔════════════════════════════════════════════════════════╗");
            Log.d(TAG, "║  ✅✅✅ SUCCESS! RESTRICTION TRIGGERED! ✅✅✅        ║");
            Log.d(TAG, "╚════════════════════════════════════════════════════════╝");
            Log.d(TAG, "");
            Log.e(TAG, "🔴 EXCEPTION TYPE: " + e.getClass().getSimpleName());
            Log.e(TAG, "🔴 MESSAGE: " + e.getMessage());
            Log.d(TAG, "");
            Log.d(TAG, "═══ THIS IS THE ERROR YOU WANTED TO SEE! ═══");
            Log.d(TAG, "");
            Log.d(TAG, "Android 15 blocked the background activity launch!");
            Log.d(TAG, "");
            e.printStackTrace();

        } catch (Exception e) {
            Log.e(TAG, "Unexpected exception: " + e.getClass().getName());
            Log.e(TAG, "Message: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Schedule the test and kill the app
     */
    public static void scheduleAndKillApp(Context context) {
        Log.d(TAG, "");
        Log.d(TAG, "╔════════════════════════════════════════════════════════╗");
        Log.d(TAG, "║  EXTREME FAILURE TEST - Kill App & Launch            ║");
        Log.d(TAG, "╚════════════════════════════════════════════════════════╝");
        Log.d(TAG, "");
        Log.d(TAG, "This test will:");
        Log.d(TAG, "1. ⏰ Schedule alarm for 10 seconds");
        Log.d(TAG, "2. 💀 KILL the app process");
        Log.d(TAG, "3. ⏰ Alarm fires (app is dead)");
        Log.d(TAG, "4. 🚀 Try to launch activity");
        Log.d(TAG, "5. ❌ Should see BackgroundActivityStartedException");
        Log.d(TAG, "");

        Toast.makeText(context,
            "⚠️ EXTREME TEST ⚠️\n\n" +
            "App will be KILLED in 3 seconds!\n" +
            "Alarm will fire 10s later\n" +
            "Watch logcat for results\n\n" +
            "adb logcat -s BGLaunchTest",
            Toast.LENGTH_LONG).show();

        // Schedule alarm
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(context, KillAppAndLaunchTest.class);
        intent.setAction(ACTION_LAUNCH_FROM_DEAD);

        int flags = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
            context, 99999, intent, flags);

        long triggerTime = System.currentTimeMillis() + 10000; // 10 seconds

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
                    Log.d(TAG, "✅ Alarm scheduled for 10 seconds from now");
                } else {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
                    Log.d(TAG, "✅ Alarm scheduled (inexact)");
                }
            } else {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
                Log.d(TAG, "✅ Alarm scheduled for 10 seconds from now");
            }
        } catch (Exception e) {
            Log.e(TAG, "❌ Failed to schedule alarm: " + e.getMessage());
            return;
        }

        // Kill app after brief delay (3 seconds)
        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
            Log.d(TAG, "");
            Log.d(TAG, "════════════════════════════════════════════════════");
            Log.d(TAG, "💀 KILLING APP PROCESS NOW!");
            Log.d(TAG, "════════════════════════════════════════════════════");
            Log.d(TAG, "App will restart when alarm fires in ~7 seconds...");
            Log.d(TAG, "Keep logcat running: adb logcat -s BGLaunchTest");
            Log.d(TAG, "");

            // Force kill the app
            Process.killProcess(Process.myPid());

        }, 3000);
    }
}

