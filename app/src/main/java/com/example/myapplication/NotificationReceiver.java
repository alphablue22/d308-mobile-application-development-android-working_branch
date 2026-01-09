package com.example.myapplication;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.media3.common.util.Log;

public class NotificationReceiver extends BroadcastReceiver {

    private static final String CHANNEL_ID = "ExcursionNotifications"; // Choose a unique ID

    @Override
    public void onReceive(Context context, Intent intent) {
        Log.d("NotificationReceiver", "onReceive called"); // Debugging log

        // Log all extras from the intent for debugging
        Log.d("NotificationReceiver", "onReceive: Received extras: " + intent.getExtras());

        createNotificationChannel(context); // Ensure the channel exists

        // Determine the type of notification
        boolean isVacationNotification = intent.getBooleanExtra("isVacationNotification", false);
        Log.d("NotificationReceiver", "onReceive: isVacationNotification=" + isVacationNotification);

        // Build notification based on type
        if (isVacationNotification) {
            handleVacationNotification(context, intent);
        } else {
            handleExcursionNotification(context, intent);
        }
    }

    private void handleExcursionNotification(Context context, Intent intent) {
        String excursionName = intent.getStringExtra("excursionName");
        int excursionID = intent.getIntExtra("excursionID", -1);

        // Log debugging info for excursion notifications
        Log.d("NotificationReceiver", "handleExcursionNotification: Received excursionName=" + excursionName + ", excursionID=" + excursionID);

        if (excursionName == null) {
            Log.e("NotificationReceiver", "handleExcursionNotification: Excursion name is null");
            return;
        }

        String notificationText = "Excursion " + excursionName + " is happening today!";
        Log.d("NotificationReceiver", "handleExcursionNotification: Notification text=" + notificationText);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground) // Replace with your icon
                .setContentTitle("Excursion Reminder")
                .setContentText(notificationText)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);

        NotificationManager notificationManager = context.getSystemService(NotificationManager.class);
        notificationManager.notify(excursionID, builder.build());

        // Log confirmation of notification sent
        Log.d("NotificationReceiver", "handleExcursionNotification: Notification sent for excursionID=" + excursionID);
    }

    private void handleVacationNotification(Context context, Intent intent) {
        String vacationTitle = intent.getStringExtra("vacationTitle");
        boolean isStart = intent.getBooleanExtra("isStart", false);
        int notificationID = intent.getIntExtra("notificationID", -1);

        // Log debugging info for vacation notifications
        Log.d("NotificationReceiver", "handleVacationNotification: Received vacationTitle=" + vacationTitle + ", isStart=" + isStart + ", notificationID=" + notificationID);

        if (vacationTitle == null) {
            Log.e("NotificationReceiver", "handleVacationNotification: Vacation title is null");
            return;
        }

        String alertType = isStart ? "Starting" : "Ending";
        String notificationText = "Vacation " + vacationTitle + " is " + alertType + " today!";
        Log.d("NotificationReceiver", "handleVacationNotification: Notification text=" + notificationText);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground) // Replace with your icon
                .setContentTitle("Vacation Alert")
                .setContentText(notificationText)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);

        NotificationManager notificationManager = context.getSystemService(NotificationManager.class);
        notificationManager.notify(notificationID, builder.build());

        // Log confirmation of notification sent
        Log.d("NotificationReceiver", "handleVacationNotification: Notification sent for notificationID=" + notificationID);
    }

    private void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Excursion Notifications"; // Your channel name
            String description = "Notifications for excursion events"; // Your description
            int importance = NotificationManager.IMPORTANCE_DEFAULT;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);

            NotificationManager notificationManager = context.getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);

            // Log confirmation of channel creation
            Log.d("NotificationReceiver", "Notification channel created with ID=" + CHANNEL_ID);
        }
    }
}