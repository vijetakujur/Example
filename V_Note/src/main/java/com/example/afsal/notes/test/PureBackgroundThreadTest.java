package com.example.afsal.notes.test;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import com.example.afsal.notes.views.MainActivity;

/**
 * PURE BACKGROUND THREAD TEST - This SHOULD trigger the restriction!
 *
 * This test uses a PLAIN THREAD (not AlarmManager, not BroadcastReceiver)
 * to attempt a background launch. This removes ALL exemptions.
 *
 * Key differences from previous tests:
 * ❌ NO AlarmManager (no exemption)
 * ❌ NO BroadcastReceiver (no exemption)
 * ❌ NO System broadcast (no exemption)
 * ✅ PLAIN THREAD (should be BLOCKED!)
 *
 * This is the pattern that Android 15 ACTUALLY blocks!
 */
public class PureBackgroundThreadTest extends Service {

    private static final String TAG = "BGLaunchTest";
    private Thread backgroundThread;

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d(TAG, "");
        Log.d(TAG, "╔════════════════════════════════════════════════════════╗");
        Log.d(TAG, "║  PURE THREAD TEST - Should Actually Block!           ║");
        Log.d(TAG, "╚════════════════════════════════════════════════════════╝");
        Log.d(TAG, "");
        Log.d(TAG, "This test uses a PLAIN BACKGROUND THREAD");
        Log.d(TAG, "❌ NO AlarmManager");
        Log.d(TAG, "❌ NO BroadcastReceiver");
        Log.d(TAG, "❌ NO System broadcasts");
        Log.d(TAG, "");
        Log.d(TAG, "This should be BLOCKED on Android 15!");
        Log.d(TAG, "");

        Toast.makeText(this,
            "🎯 PURE THREAD TEST\n\n" +
            "Using plain thread (no exemptions)\n" +
            "Press HOME now!\n\n" +
            "Launch in 10 seconds\n" +
            "This SHOULD be blocked!",
            Toast.LENGTH_LONG).show();

        // Phase 1: Stop the service to remove foreground context
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Log.d(TAG, "⏰ 5 seconds remaining...");
            Log.d(TAG, "   Make sure app is in background!");
        }, 5000);

        // Phase 2: Stop service
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Log.d(TAG, "");
            Log.d(TAG, "════════════════════════════════════════════════════");
            Log.d(TAG, "STOPPING SERVICE - Removing foreground context");
            Log.d(TAG, "════════════════════════════════════════════════════");
            Log.d(TAG, "Service will stop, thread will continue...");
            Log.d(TAG, "");

            // Start the thread BEFORE stopping service
            startBackgroundThread();

            // Stop service to remove all context
            stopSelf();

        }, 7000);

        return START_NOT_STICKY;
    }

    /**
     * Start a plain background thread (NO exemptions!)
     */
    private void startBackgroundThread() {
        backgroundThread = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    // Wait 3 seconds (service will be stopped by then)
                    Thread.sleep(3000);

                    Log.d(TAG, "");
                    Log.d(TAG, "════════════════════════════════════════════════════");
                    Log.d(TAG, "🧵 PLAIN THREAD: Attempting Launch");
                    Log.d(TAG, "════════════════════════════════════════════════════");
                    Log.d(TAG, "Context: ApplicationContext (no service)");
                    Log.d(TAG, "Thread: Plain Thread (NOT BroadcastReceiver)");
                    Log.d(TAG, "Trigger: None (NOT AlarmManager)");
                    Log.d(TAG, "Exemptions: NONE ❌");
                    Log.d(TAG, "");
                    Log.d(TAG, "Expected: BackgroundActivityStartException");
                    Log.d(TAG, "");

                    // Get application context (detached from any service/activity)
                    Context appContext = getApplicationContext();

                    Intent intent = new Intent(appContext, MainActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

                    Log.d(TAG, "🚀 Calling startActivity() from plain thread...");

                    // This SHOULD be blocked!
                    appContext.startActivity(intent);

                    Log.d(TAG, "");
                    Log.d(TAG, "════════════════════════════════════════════════════");
                    Log.d(TAG, "⚠️  UNEXPECTED: Activity launched successfully!");
                    Log.d(TAG, "════════════════════════════════════════════════════");
                    Log.d(TAG, "The plain thread launch succeeded.");
                    Log.d(TAG, "");
                    Log.d(TAG, "Possible reasons:");
                    Log.d(TAG, "1. App still has some retained context");
                    Log.d(TAG, "2. Device has developer exemptions enabled");
                    Log.d(TAG, "3. SYSTEM_ALERT_WINDOW permission granted");
                    Log.d(TAG, "4. Android 15 may have grace period for recently stopped services");
                    Log.d(TAG, "");

                } catch (InterruptedException e) {
                    Log.e(TAG, "Thread interrupted: " + e.getMessage());

                } catch (SecurityException | IllegalStateException e) {
                    Log.d(TAG, "");
                    Log.d(TAG, "╔════════════════════════════════════════════════════════╗");
                    Log.d(TAG, "║  ✅✅✅ SUCCESS! RESTRICTION TRIGGERED! ✅✅✅        ║");
                    Log.d(TAG, "╚════════════════════════════════════════════════════════╝");
                    Log.d(TAG, "");
                    Log.e(TAG, "🔴 EXCEPTION TYPE: " + e.getClass().getSimpleName());
                    Log.e(TAG, "🔴 MESSAGE: " + e.getMessage());
                    Log.d(TAG, "");
                    Log.d(TAG, "═══════════════════════════════════════════════════");
                    Log.d(TAG, "THIS IS THE RESTRICTION YOU WANTED TO SEE!");
                    Log.d(TAG, "═══════════════════════════════════════════════════");
                    Log.d(TAG, "");
                    Log.d(TAG, "Android 15 blocked the background activity launch!");
                    Log.d(TAG, "");
                    Log.d(TAG, "Why it was blocked:");
                    Log.d(TAG, "• Plain thread (not BroadcastReceiver)");
                    Log.d(TAG, "• No AlarmManager trigger");
                    Log.d(TAG, "• No system broadcast");
                    Log.d(TAG, "• No foreground context");
                    Log.d(TAG, "• NO EXEMPTIONS!");
                    Log.d(TAG, "");
                    Log.d(TAG, "Full stack trace:");
                    e.printStackTrace();
                    Log.d(TAG, "");

                } catch (Exception e) {
                    Log.e(TAG, "Unexpected exception: " + e.getClass().getName());
                    Log.e(TAG, "Message: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        });

        backgroundThread.start();
        Log.d(TAG, "✅ Background thread started (will run after service stops)");
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "");
        Log.d(TAG, "🛑 Service destroyed - ALL context removed");
        Log.d(TAG, "   Thread is still running (no exemptions)");
        Log.d(TAG, "   Waiting for thread launch attempt...");
        Log.d(TAG, "");
    }
}

