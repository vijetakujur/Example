package com.example.afsal.notes.test;

import android.app.ActivityManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import com.example.afsal.notes.views.MainActivity;

import java.util.List;

/**
 * FORCE Android 15 Background Launch Restriction to FAIL
 *
 * This test is designed to TRIGGER the restriction and show the actual error.
 *
 * Strategy:
 * 1. Start service from foreground
 * 2. App goes to background
 * 3. Service stops itself (removes foreground context)
 * 4. Wait for app to be fully backgrounded
 * 5. Try to launch activity from DETACHED context (should FAIL)
 *
 * Expected Result: BackgroundActivityStartedException or silent failure
 */
public class ForceBackgroundLaunchFailure extends Service {

    private static final String TAG = "BGLaunchTest";
    private Handler handler = new Handler(Looper.getMainLooper());

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d(TAG, "╔════════════════════════════════════════════════════════╗");
        Log.d(TAG, "║  FORCE FAILURE TEST - Android 15 Restriction         ║");
        Log.d(TAG, "╚════════════════════════════════════════════════════════╝");
        Log.d(TAG, "Android Version: " + Build.VERSION.SDK_INT);
        Log.d(TAG, "Target SDK: " + getApplicationInfo().targetSdkVersion);
        Log.d(TAG, "");
        Log.d(TAG, "⚠️  This test is DESIGNED TO FAIL on Android 15");
        Log.d(TAG, "⚠️  We're intentionally violating the restriction");
        Log.d(TAG, "");

        Toast.makeText(this,
            "⚠️ FAILURE TEST STARTED ⚠️\n\n" +
            "1. Press HOME NOW!\n" +
            "2. Service will stop itself\n" +
            "3. Then try to launch activity\n" +
            "4. Should see BackgroundActivityStartedException\n\n" +
            "Wait 15 seconds...",
            Toast.LENGTH_LONG).show();

        // Phase 1: Give user time to background the app (5 seconds)
        handler.postDelayed(() -> {
            Log.d(TAG, "");
            Log.d(TAG, "⏰ 10 seconds remaining...");
            Log.d(TAG, "   Make sure app is in background!");

            boolean isBackground = !isAppInForeground();
            Log.d(TAG, "   Current state: " + (isBackground ? "BACKGROUND ✅" : "FOREGROUND ❌"));

            if (!isBackground) {
                Log.w(TAG, "   ⚠️  WARNING: App still in foreground! Press HOME!");
            }
        }, 5000);

        // Phase 2: Stop the service to remove foreground context (10 seconds)
        handler.postDelayed(() -> {
            Log.d(TAG, "");
            Log.d(TAG, "════════════════════════════════════════════════════");
            Log.d(TAG, "PHASE 1: Removing Service Context");
            Log.d(TAG, "════════════════════════════════════════════════════");
            Log.d(TAG, "Stopping service to remove foreground privileges...");
            Log.d(TAG, "This simulates a truly backgrounded scenario.");
            Log.d(TAG, "");

            // Stop the service but schedule the launch attempt
            scheduleBackgroundLaunch();
            stopSelf();

        }, 10000);

        return START_NOT_STICKY;
    }

    /**
     * Schedule a launch attempt AFTER service is stopped
     */
    private void scheduleBackgroundLaunch() {
        // Use a separate handler that persists after service stops
        new Handler(Looper.getMainLooper()).postDelayed(() -> {

            Log.d(TAG, "");
            Log.d(TAG, "════════════════════════════════════════════════════");
            Log.d(TAG, "PHASE 2: Attempting Launch from Background");
            Log.d(TAG, "════════════════════════════════════════════════════");
            Log.d(TAG, "Service has stopped (no foreground context)");
            Log.d(TAG, "App should be fully backgrounded");
            Log.d(TAG, "");

            attemptFailedLaunch();

        }, 5000); // 5 seconds after service stops
    }

    /**
     * This should FAIL on Android 15
     */
    private void attemptFailedLaunch() {
        Context appContext = getApplicationContext();

        // Check app state
        ActivityManager activityManager = (ActivityManager) appContext.getSystemService(Context.ACTIVITY_SERVICE);
        List<ActivityManager.RunningAppProcessInfo> appProcesses = activityManager.getRunningAppProcesses();
        boolean isBackground = true;

        if (appProcesses != null) {
            final String packageName = appContext.getPackageName();
            for (ActivityManager.RunningAppProcessInfo appProcess : appProcesses) {
                if (appProcess.processName.equals(packageName)) {
                    isBackground = appProcess.importance != ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND;
                    Log.d(TAG, "📊 Process State:");
                    Log.d(TAG, "   - Process: " + appProcess.processName);
                    Log.d(TAG, "   - Importance: " + appProcess.importance);
                    Log.d(TAG, "   - Is Background: " + isBackground);
                    break;
                }
            }
        }

        Log.d(TAG, "");
        Log.d(TAG, "🚀 Attempting startActivity() from background...");
        Log.d(TAG, "   Context: ApplicationContext (detached from Activity/Service)");
        Log.d(TAG, "   Service: STOPPED");
        Log.d(TAG, "   App State: " + (isBackground ? "BACKGROUND" : "FOREGROUND"));
        Log.d(TAG, "");

        try {
            Intent activityIntent = new Intent(appContext, MainActivity.class);
            activityIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

            Log.d(TAG, "📱 Calling startActivity()...");
            Log.d(TAG, "");

            // This SHOULD be blocked on Android 15
            appContext.startActivity(activityIntent);

            Log.d(TAG, "══════════════════════════════════════════════════��═");
            Log.d(TAG, "❌ TEST FAILED TO TRIGGER RESTRICTION!");
            Log.d(TAG, "════════════════════════════════════════════════════");
            Log.d(TAG, "");
            Log.d(TAG, "The activity launched successfully, which means:");
            Log.d(TAG, "");
            Log.d(TAG, "Possible reasons:");
            Log.d(TAG, "1. ⚠️  App was NOT fully backgrounded");
            Log.d(TAG, "2. ⚠️  Your device has exemptions enabled");
            Log.d(TAG, "3. ⚠️  Application context maintains some privileges");
            Log.d(TAG, "4. ⚠️  Android 15 allows this specific pattern");
            Log.d(TAG, "");
            Log.d(TAG, "To FORCE the error, try:");
            Log.d(TAG, "- Remove app from recent apps");
            Log.d(TAG, "- Disable 'Display over other apps' permission");
            Log.d(TAG, "- Check Developer Options for exemptions");
            Log.d(TAG, "");

        } catch (SecurityException | IllegalStateException e) {
            Log.d(TAG, "");
            Log.d(TAG, "╔════════════════════════════════════════════════════════╗");
            Log.d(TAG, "║  ✅ SUCCESS! ANDROID 15 RESTRICTION TRIGGERED!        ║");
            Log.d(TAG, "╚════════════════════════════════════════════════════════╝");
            Log.d(TAG, "");
            Log.e(TAG, "🔴 EXCEPTION TYPE: " + e.getClass().getSimpleName());
            Log.e(TAG, "🔴 EXCEPTION MESSAGE: " + e.getMessage());
            Log.d(TAG, "");
            Log.d(TAG, "This is EXPECTED behavior on Android 15!");
            Log.d(TAG, "The background activity launch was BLOCKED.");
            Log.d(TAG, "");
            Log.d(TAG, "Full stack trace:");
            e.printStackTrace();
            Log.d(TAG, "");
            Log.d(TAG, "════════════════════════════════════════════════════");
            Log.d(TAG, "HOW TO FIX IN PRODUCTION:");
            Log.d(TAG, "════════════════════════════════════════════════════");
            Log.d(TAG, "");
            Log.d(TAG, "Option 1: Use Notification");
            Log.d(TAG, "  - Show notification to user");
            Log.d(TAG, "  - User taps notification");
            Log.d(TAG, "  - PendingIntent launches activity (allowed)");
            Log.d(TAG, "");
            Log.d(TAG, "Option 2: Use PendingIntent with opt-in");
            Log.d(TAG, "  - ActivityOptions options = ActivityOptions.makeBasic();");
            Log.d(TAG, "  - options.setPendingIntentCreatorBackgroundActivityStartMode(");
            Log.d(TAG, "      ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED);");
            Log.d(TAG, "  - PendingIntent.getActivity(..., options.toBundle());");
            Log.d(TAG, "");
            Log.d(TAG, "Option 3: Request SYSTEM_ALERT_WINDOW permission");
            Log.d(TAG, "  - For critical system-like apps only");
            Log.d(TAG, "  - Requires user approval");
            Log.d(TAG, "");

        } catch (Exception e) {
            Log.e(TAG, "");
            Log.e(TAG, "⚠️  UNEXPECTED EXCEPTION: " + e.getClass().getName());
            Log.e(TAG, "⚠️  MESSAGE: " + e.getMessage());
            Log.e(TAG, "");
            e.printStackTrace();
        }

        Log.d(TAG, "════════════════════════════════════════════════════");
        Log.d(TAG, "Test completed");
        Log.d(TAG, "════════════════════════════════════════════════════");
    }

    /**
     * Check if app is in foreground
     */
    private boolean isAppInForeground() {
        ActivityManager activityManager = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
        List<ActivityManager.RunningAppProcessInfo> appProcesses = activityManager.getRunningAppProcesses();
        if (appProcesses == null) {
            return false;
        }
        final String packageName = getPackageName();
        for (ActivityManager.RunningAppProcessInfo appProcess : appProcesses) {
            if (appProcess.importance == ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND
                && appProcess.processName.equals(packageName)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "");
        Log.d(TAG, "🛑 Service destroyed - foreground context removed");
        Log.d(TAG, "   Waiting for background launch attempt...");
        Log.d(TAG, "");
    }
}

