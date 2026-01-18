package com.example.afsal.notes.utils;

import android.app.ActivityOptions;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import com.example.afsal.notes.R;
import com.example.afsal.notes.views.MainActivity;

/**
 * Android 15 Compliant Notification Helper
 *
 * This class handles notifications with Android 15's background launch restrictions.
 * Uses best practices: Notifications instead of direct launches.
 *
 * Usage:
 *   NotificationHelper.showReminderNotification(context, "Title", "Message", noteId);
 */
public class NotificationHelper {

    private static final String CHANNEL_ID = "vnote_reminders";
    private static final String CHANNEL_NAME = "Note Reminders";
    private static final int DEFAULT_NOTIFICATION_ID = 1;

    /**
     * Initialize notification channel (call in Application.onCreate() or MainActivity)
     */
    public static void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Notifications for note reminders and alerts");
            channel.enableVibration(true);
            channel.enableLights(true);

            NotificationManager notificationManager =
                context.getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }

    /**
     * Show reminder notification - RECOMMENDED APPROACH for Android 15
     *
     * This is the safest way to handle reminders. User taps notification to open app.
     * Always works, never blocked by Android 15.
     *
     * @param context Application context
     * @param title Notification title
     * @param message Notification message
     * @param noteId Note ID to open (optional, pass -1 if not needed)
     */
    public static void showReminderNotification(Context context, String title,
                                                String message, int noteId) {
        // Create intent to open app
        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

        if (noteId != -1) {
            intent.putExtra("noteId", noteId);
            intent.putExtra("action", "openNote");
        }

        // Create PendingIntent with Android 15 compatibility
        PendingIntent pendingIntent = createCompatPendingIntent(context, intent, noteId);

        // Build notification
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification) // Make sure this exists
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true) // Dismiss when tapped
            .setContentIntent(pendingIntent)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC);

        // Show notification
        NotificationManager notificationManager =
            (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        int notificationId = (noteId != -1) ? noteId : DEFAULT_NOTIFICATION_ID;
        notificationManager.notify(notificationId, builder.build());
    }

    /**
     * Show notification with big text style (for longer messages)
     */
    public static void showBigTextNotification(Context context, String title,
                                               String shortText, String longText, int noteId) {
        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

        if (noteId != -1) {
            intent.putExtra("noteId", noteId);
        }

        PendingIntent pendingIntent = createCompatPendingIntent(context, intent, noteId);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(shortText)
            .setStyle(new NotificationCompat.BigTextStyle()
                .bigText(longText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true);

        NotificationManager notificationManager =
            (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        int notificationId = (noteId != -1) ? noteId : DEFAULT_NOTIFICATION_ID;
        notificationManager.notify(notificationId, builder.build());
    }

    /**
     * Create PendingIntent with Android 15 opt-in flag
     *
     * This adds the explicit opt-in for background activity launches on Android 15+.
     * Falls back to regular PendingIntent on older versions.
     */
    private static PendingIntent createCompatPendingIntent(Context context,
                                                           Intent intent, int requestCode) {
        int flags = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;

        // Android 15+ (API 35+): Add opt-in flag
        if (Build.VERSION.SDK_INT >= 35) {
            try {
                ActivityOptions options = ActivityOptions.makeBasic();

                // Explicit opt-in for background activity launch
                // This tells Android 15 that we intentionally want to allow
                // this PendingIntent to launch activities from background
                options.setPendingIntentCreatorBackgroundActivityStartMode(
                    ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED
                );

                return PendingIntent.getActivity(
                    context,
                    requestCode,
                    intent,
                    flags,
                    options.toBundle()
                );

            } catch (Exception e) {
                // If reflection fails, fall back to regular PendingIntent
                android.util.Log.w("NotificationHelper",
                    "Failed to set Android 15 opt-in flag: " + e.getMessage());
            }
        }

        // Android 14 and below: Regular PendingIntent
        return PendingIntent.getActivity(context, requestCode, intent, flags);
    }

    /**
     * Show notification with action buttons
     */
    public static void showNotificationWithActions(Context context, String title,
                                                   String message, int noteId) {
        Intent openIntent = new Intent(context, MainActivity.class);
        openIntent.putExtra("noteId", noteId);
        openIntent.putExtra("action", "openNote");

        Intent dismissIntent = new Intent(context, MainActivity.class);
        dismissIntent.putExtra("action", "dismiss");

        PendingIntent openPendingIntent = createCompatPendingIntent(context, openIntent, noteId);
        PendingIntent dismissPendingIntent = createCompatPendingIntent(context, dismissIntent, noteId + 1000);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(openPendingIntent)
            .addAction(R.drawable.ic_action_editor_mode_edit, "Open", openPendingIntent)
            .addAction(R.drawable.ic_action_navigation_cancel, "Dismiss", dismissPendingIntent)
            .setAutoCancel(true);

        NotificationManager notificationManager =
            (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        notificationManager.notify(noteId, builder.build());
    }

    /**
     * Cancel a specific notification
     */
    public static void cancelNotification(Context context, int notificationId) {
        NotificationManager notificationManager =
            (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        notificationManager.cancel(notificationId);
    }

    /**
     * Cancel all notifications
     */
    public static void cancelAllNotifications(Context context) {
        NotificationManager notificationManager =
            (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        notificationManager.cancelAll();
    }
}

