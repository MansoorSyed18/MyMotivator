package com.lifegrid.app.alarm;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.IBinder;
import android.os.PowerManager;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import com.lifegrid.app.R;

public class AlarmForegroundService extends Service {
    private static final String TAG = "LifeGridAlarmService";
    public static final String CHANNEL_ID = "lifegrid_alarm_channel_v1";
    public static final int NOTIFICATION_ID = 4401;

    public static final String ACTION_START_ALARM = "com.lifegrid.app.ACTION_START_ALARM";
    public static final String ACTION_STOP_ALARM = "com.lifegrid.app.ACTION_STOP_ALARM";
    public static final String ACTION_SNOOZE_ALARM = "com.lifegrid.app.ACTION_SNOOZE_ALARM";
    public static final String ACTION_ALARM_DISMISSED_BROADCAST = "com.lifegrid.app.ACTION_ALARM_DISMISSED";

    private PowerManager.WakeLock wakeLock;

    private long currentActivityId = 0L;
    private String currentTitle = "LifeGrid Alarm";
    private String currentCategory = "Routine";
    private String currentStartTime = "";
    private String currentEndTime = "";
    private String currentSound = "gentle_chime";
    private int currentSnoozeMinutes = 5;
    private boolean currentVibrate = true;
    private String currentTimezone = AlarmScheduler.DEFAULT_TIMEZONE;

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent == null || intent.getAction() == null) {
            return START_NOT_STICKY;
        }

        String action = intent.getAction();
        if (ACTION_STOP_ALARM.equals(action)) {
            Log.i(TAG, "Stopping alarm (dismissed by user). Activity is NOT auto-completed.");
            AlarmSoundPlayer.stopAll();
            releaseWakeLock();
            sendBroadcast(new Intent(ACTION_ALARM_DISMISSED_BROADCAST).setPackage(getPackageName()));
            stopForegroundCompat();
            stopSelf();
            return START_NOT_STICKY;
        }

        if (ACTION_SNOOZE_ALARM.equals(action)) {
            long actId = intent.getLongExtra(AlarmScheduler.EXTRA_ACTIVITY_ID, currentActivityId);
            String title = intent.hasExtra(AlarmScheduler.EXTRA_TITLE) ? intent.getStringExtra(AlarmScheduler.EXTRA_TITLE) : currentTitle;
            String category = intent.hasExtra(AlarmScheduler.EXTRA_CATEGORY) ? intent.getStringExtra(AlarmScheduler.EXTRA_CATEGORY) : currentCategory;
            String start = intent.hasExtra(AlarmScheduler.EXTRA_START_TIME) ? intent.getStringExtra(AlarmScheduler.EXTRA_START_TIME) : currentStartTime;
            String end = intent.hasExtra(AlarmScheduler.EXTRA_END_TIME) ? intent.getStringExtra(AlarmScheduler.EXTRA_END_TIME) : currentEndTime;
            String sound = intent.hasExtra(AlarmScheduler.EXTRA_SOUND) ? intent.getStringExtra(AlarmScheduler.EXTRA_SOUND) : currentSound;
            int snoozeMin = intent.getIntExtra(AlarmScheduler.EXTRA_SNOOZE_MINUTES, currentSnoozeMinutes);
            boolean vib = intent.getBooleanExtra(AlarmScheduler.EXTRA_VIBRATE, currentVibrate);
            String tz = intent.hasExtra(AlarmScheduler.EXTRA_TIMEZONE) ? intent.getStringExtra(AlarmScheduler.EXTRA_TIMEZONE) : currentTimezone;

            Log.i(TAG, "Snoozing alarm activityId=" + actId + " for " + snoozeMin + " min.");
            AlarmSoundPlayer.stopAll();
            releaseWakeLock();
            AlarmScheduler.scheduleSnooze(this, actId, title, category, start, end, sound, snoozeMin, vib, tz);
            sendBroadcast(new Intent(ACTION_ALARM_DISMISSED_BROADCAST).setPackage(getPackageName()));
            stopForegroundCompat();
            stopSelf();
            return START_NOT_STICKY;
        }

        if (ACTION_START_ALARM.equals(action)) {
            currentActivityId = intent.getLongExtra(AlarmScheduler.EXTRA_ACTIVITY_ID, 0L);
            currentTitle = safeStr(intent.getStringExtra(AlarmScheduler.EXTRA_TITLE), "LifeGrid Alarm");
            currentCategory = safeStr(intent.getStringExtra(AlarmScheduler.EXTRA_CATEGORY), "Routine");
            currentStartTime = safeStr(intent.getStringExtra(AlarmScheduler.EXTRA_START_TIME), "");
            currentEndTime = safeStr(intent.getStringExtra(AlarmScheduler.EXTRA_END_TIME), "");
            currentSound = safeStr(intent.getStringExtra(AlarmScheduler.EXTRA_SOUND), "gentle_chime");
            currentSnoozeMinutes = Math.max(1, intent.getIntExtra(AlarmScheduler.EXTRA_SNOOZE_MINUTES, 5));
            currentVibrate = intent.getBooleanExtra(AlarmScheduler.EXTRA_VIBRATE, true);
            currentTimezone = safeStr(intent.getStringExtra(AlarmScheduler.EXTRA_TIMEZONE), AlarmScheduler.DEFAULT_TIMEZONE);

            acquireWakeLock();
            Notification notification = buildAlarmNotification();
            startForegroundCompat(notification);

            // Prevent duplicate playback by stopping any active sound before restarting
            AlarmSoundPlayer.startAlarm(this, currentSound, currentVibrate);

            // Attempt launching full-screen ringing UI immediately (also attached as fullScreenIntent)
            try {
                Intent ringIntent = buildRingActivityIntent();
                startActivity(ringIntent);
            } catch (Exception e) {
                Log.w(TAG, "Direct activity launch blocked (fullScreenIntent notification remains active)", e);
            }
        }

        return START_NOT_STICKY;
    }

    private Intent buildRingActivityIntent() {
        Intent ring = new Intent(this, AlarmRingingActivity.class);
        ring.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        ring.putExtra(AlarmScheduler.EXTRA_ACTIVITY_ID, currentActivityId);
        ring.putExtra(AlarmScheduler.EXTRA_TITLE, currentTitle);
        ring.putExtra(AlarmScheduler.EXTRA_CATEGORY, currentCategory);
        ring.putExtra(AlarmScheduler.EXTRA_START_TIME, currentStartTime);
        ring.putExtra(AlarmScheduler.EXTRA_END_TIME, currentEndTime);
        ring.putExtra(AlarmScheduler.EXTRA_SOUND, currentSound);
        ring.putExtra(AlarmScheduler.EXTRA_SNOOZE_MINUTES, currentSnoozeMinutes);
        ring.putExtra(AlarmScheduler.EXTRA_VIBRATE, currentVibrate);
        ring.putExtra(AlarmScheduler.EXTRA_TIMEZONE, currentTimezone);
        return ring;
    }

    private Notification buildAlarmNotification() {
        int flags = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;

        PendingIntent fullScreenPi = PendingIntent.getActivity(this, 1001, buildRingActivityIntent(), flags);

        Intent stopIntent = new Intent(this, AlarmForegroundService.class);
        stopIntent.setAction(ACTION_STOP_ALARM);
        PendingIntent stopPi = PendingIntent.getService(this, 1002, stopIntent, flags);

        Intent snoozeIntent = new Intent(this, AlarmForegroundService.class);
        snoozeIntent.setAction(ACTION_SNOOZE_ALARM);
        snoozeIntent.putExtra(AlarmScheduler.EXTRA_ACTIVITY_ID, currentActivityId);
        snoozeIntent.putExtra(AlarmScheduler.EXTRA_TITLE, currentTitle);
        snoozeIntent.putExtra(AlarmScheduler.EXTRA_CATEGORY, currentCategory);
        snoozeIntent.putExtra(AlarmScheduler.EXTRA_START_TIME, currentStartTime);
        snoozeIntent.putExtra(AlarmScheduler.EXTRA_END_TIME, currentEndTime);
        snoozeIntent.putExtra(AlarmScheduler.EXTRA_SOUND, currentSound);
        snoozeIntent.putExtra(AlarmScheduler.EXTRA_SNOOZE_MINUTES, currentSnoozeMinutes);
        snoozeIntent.putExtra(AlarmScheduler.EXTRA_VIBRATE, currentVibrate);
        snoozeIntent.putExtra(AlarmScheduler.EXTRA_TIMEZONE, currentTimezone);
        PendingIntent snoozePi = PendingIntent.getService(this, 1003, snoozeIntent, flags);

        String timeText = currentStartTime.isEmpty()
                ? "Scheduled now"
                : ("Scheduled: " + trimTime(currentStartTime) + (currentEndTime.isEmpty() ? "" : " - " + trimTime(currentEndTime)));

        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_alarm_notif)
                .setContentTitle("LifeGrid Alarm: " + currentTitle)
                .setContentText(timeText)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setOngoing(true)
                .setAutoCancel(false)
                .setSound(null) // Sound is handled cleanly by AlarmSoundPlayer with USAGE_ALARM
                .setFullScreenIntent(fullScreenPi, true)
                .setContentIntent(fullScreenPi)
                .addAction(0, "Snooze (" + currentSnoozeMinutes + "m)", snoozePi)
                .addAction(0, "Stop Alarm", stopPi)
                .build();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "LifeGrid Activity Alarms",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("High-priority ringing alarms for scheduled LifeGrid activities");
            channel.setSound(null, null);
            channel.enableVibration(false); // Vibration controlled directly by AlarmSoundPlayer per activity
            channel.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
            channel.setBypassDnd(true);

            NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm != null) {
                nm.createNotificationChannel(channel);
            }
        }
    }

    private void startForegroundCompat(Notification notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);
        } else {
            startForeground(NOTIFICATION_ID, notification);
        }
    }

    private void stopForegroundCompat() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE);
        } else {
            stopForeground(true);
        }
    }

    private void acquireWakeLock() {
        try {
            if (wakeLock == null) {
                PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
                if (pm != null) {
                    wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "LifeGrid:AlarmWakeLock");
                    wakeLock.setReferenceCounted(false);
                }
            }
            if (wakeLock != null && !wakeLock.isHeld()) {
                // Max 10 minutes safety timeout so battery is never drained permanently
                wakeLock.acquire(10 * 60 * 1000L);
            }
        } catch (Exception ignored) {
        }
    }

    private void releaseWakeLock() {
        try {
            if (wakeLock != null && wakeLock.isHeld()) {
                wakeLock.release();
            }
        } catch (Exception ignored) {
        }
    }

    private String safeStr(String s, String fallback) {
        return (s != null && !s.isEmpty()) ? s : fallback;
    }

    private String trimTime(String t) {
        return t.length() >= 5 ? t.substring(0, 5) : t;
    }

    @Override
    public void onDestroy() {
        AlarmSoundPlayer.stopAll();
        releaseWakeLock();
        super.onDestroy();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
