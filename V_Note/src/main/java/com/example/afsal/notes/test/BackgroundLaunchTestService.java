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
 * Test Service to demonstrate Android 15 Background Launch Restrictions
 *
 * This service will attempt to start MainActivity from the background after a delay.
 * On Android 15 devices, this will fail with a BackgroundLaunchException.
 *
 * To test:
 * 1. Start this service from MainActivity
 * 2. Press Home button to put app in background
 * 3. Wait 5 seconds
 * 4. Check logcat for BackgroundLaunchException
 */
public class BackgroundLaunchTestService extends Service {

    private static final String TAG = "BGLaunchTest";
    private Handler handler = new Handler(Looper.getMainLooper());

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d(TAG, "===========================================");
        Log.d(TAG, "Background Launch Test Service Started");
        Log.d(TAG, "Android Version: " + android.os.Build.VERSION.SDK_INT);
        Log.d(TAG, "Target SDK: " + getApplicationInfo().targetSdkVersion);
        Log.d(TAG, "===========================================");
        Log.d(TAG, "Service started - will attempt background launch in 10 seconds");

        Toast.makeText(this, "Background test started!\n⚠️ PUT APP IN BACKGROUND NOW!\nTest runs in 10 seconds", Toast.LENGTH_LONG).show();

        // Countdown warnings
        handler.postDelayed(() -> {
            Log.d(TAG, "⏰ 5 seconds until test - make sure app is in background!");
            Toast.makeText(this, "5 seconds until test!", Toast.LENGTH_SHORT).show();
        }, 5000);

        handler.postDelayed(() -> {
            Log.d(TAG, "⏰ 3 seconds until test...");
        }, 7000);

        // Simulate background launch after 10 seconds
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                attemptBackgroundLaunch();
            }
        }, 10000);

        return START_NOT_STICKY;
    }

    /**
     * Check if the app is in foreground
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

    private void attemptBackgroundLaunch() {
        Log.d(TAG, "");
        Log.d(TAG, "========================================");
        Log.d(TAG, "🚀 STARTING BACKGROUND LAUNCH TEST");
        Log.d(TAG, "========================================");

        // Check app state BEFORE attempting launch
        boolean isInForeground = isAppInForeground();
        Log.d(TAG, "📊 App State Detection:");
        Log.d(TAG, "   - isAppInForeground(): " + isInForeground);
        Log.d(TAG, "   - Package: " + getPackageName());
        Log.d(TAG, "");

        try {
            Log.d(TAG, "📱 Creating Intent for MainActivity...");
            Intent activityIntent = new Intent(this, MainActivity.class);
            activityIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

            Log.d(TAG, "🔄 Calling startActivity()...");

            // This will throw BackgroundLaunchException on Android 15+ if app is in background
            startActivity(activityIntent);

            Log.d(TAG, "");
            Log.d(TAG, "✅ ================================");
            Log.d(TAG, "✅ ACTIVITY LAUNCHED SUCCESSFULLY");
            Log.d(TAG, "✅ ================================");

            if (isInForeground) {
                Log.d(TAG, "⚠️  App was in FOREGROUND (detected via ActivityManager)");
                Log.d(TAG, "⚠️  Background launch restriction NOT triggered");
                Log.d(TAG, "");
                Log.d(TAG, "To properly test:");
                Log.d(TAG, "1. Tap the menu test option");
                Log.d(TAG, "2. IMMEDIATELY press Home button");
                Log.d(TAG, "3. Wait for countdown");
            } else {
                Log.d(TAG, "🤔 App was in BACKGROUND (per ActivityManager)");
                Log.d(TAG, "🤔 BUT activity launch succeeded!");
                Log.d(TAG, "");
                Log.d(TAG, "This suggests one of the following:");
                Log.d(TAG, "1. The service keeps the app in a 'foreground-equivalent' state");
                Log.d(TAG, "2. Android 15 background restriction may not apply to this scenario");
                Log.d(TAG, "3. There's an exemption we're not aware of");
            }
            Log.d(TAG, "");

        } catch (Exception e) {
            Log.d(TAG, "");
            Log.d(TAG, "❌ ================================");
            Log.d(TAG, "❌ BACKGROUND LAUNCH BLOCKED!");
            Log.d(TAG, "❌ ================================");
            Log.d(TAG, "🎯 Android 15 Background Launch Restriction ACTIVE");
            Log.d(TAG, "");
            Log.e(TAG, "Exception Type: " + e.getClass().getName());
            Log.e(TAG, "Exception Message: " + e.getMessage());
            Log.d(TAG, "");
            Log.d(TAG, "This is EXPECTED behavior on Android 15+ (targetSdk 35+)");
            Log.d(TAG, "when app is in background!");
            Log.d(TAG, "");
            e.printStackTrace();
        } finally {
            Log.d(TAG, "========================================");
            Log.d(TAG, "Test completed - stopping service");
            Log.d(TAG, "========================================");
            stopSelf();
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
        Log.d(TAG, "Service destroyed");
    }
}

