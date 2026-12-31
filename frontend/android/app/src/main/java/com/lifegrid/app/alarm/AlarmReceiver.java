package com.lifegrid.app.alarm;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import androidx.core.content.ContextCompat;

public class AlarmReceiver extends BroadcastReceiver {
    private static final String TAG = "LifeGridAlarmReceiver";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null) return;

        long activityId = intent.getLongExtra(AlarmScheduler.EXTRA_ACTIVITY_ID, 0L);
        String title = intent.getStringExtra(AlarmScheduler.EXTRA_TITLE);
        String category = intent.getStringExtra(AlarmScheduler.EXTRA_CATEGORY);
        String startTime = intent.getStringExtra(AlarmScheduler.EXTRA_START_TIME);
        String endTime = intent.getStringExtra(AlarmScheduler.EXTRA_END_TIME);
        String sound = intent.getStringExtra(AlarmScheduler.EXTRA_SOUND);
        int snoozeMinutes = intent.getIntExtra(AlarmScheduler.EXTRA_SNOOZE_MINUTES, 5);
        boolean vibrate = intent.getBooleanExtra(AlarmScheduler.EXTRA_VIBRATE, true);
        boolean isSnooze = intent.getBooleanExtra(AlarmScheduler.EXTRA_IS_SNOOZE, false);
        boolean isTest = intent.getBooleanExtra(AlarmScheduler.EXTRA_IS_TEST, false);
        String timezone = intent.getStringExtra(AlarmScheduler.EXTRA_TIMEZONE);

        Log.i(TAG, "Alarm triggered: activityId=" + activityId + ", title=" + title + ", isSnooze=" + isSnooze + ", isTest=" + isTest);

        // Start foreground alarm service immediately so audio/vibration/UI survive Doze & lock screen
        Intent serviceIntent = new Intent(context, AlarmForegroundService.class);
        serviceIntent.setAction(AlarmForegroundService.ACTION_START_ALARM);
        serviceIntent.putExtra(AlarmScheduler.EXTRA_ACTIVITY_ID, activityId);
        serviceIntent.putExtra(AlarmScheduler.EXTRA_TITLE, title != null ? title : "LifeGrid Activity");
        serviceIntent.putExtra(AlarmScheduler.EXTRA_CATEGORY, category != null ? category : "Routine");
        serviceIntent.putExtra(AlarmScheduler.EXTRA_START_TIME, startTime != null ? startTime : "");
        serviceIntent.putExtra(AlarmScheduler.EXTRA_END_TIME, endTime != null ? endTime : "");
        serviceIntent.putExtra(AlarmScheduler.EXTRA_SOUND, sound != null ? sound : "gentle_chime");
        serviceIntent.putExtra(AlarmScheduler.EXTRA_SNOOZE_MINUTES, snoozeMinutes);
        serviceIntent.putExtra(AlarmScheduler.EXTRA_VIBRATE, vibrate);
        serviceIntent.putExtra(AlarmScheduler.EXTRA_IS_SNOOZE, isSnooze);
        serviceIntent.putExtra(AlarmScheduler.EXTRA_IS_TEST, isTest);
        serviceIntent.putExtra(AlarmScheduler.EXTRA_TIMEZONE, timezone != null ? timezone : AlarmScheduler.DEFAULT_TIMEZONE);

        try {
            ContextCompat.startForegroundService(context, serviceIntent);
        } catch (Exception e) {
            Log.e(TAG, "Failed to start AlarmForegroundService", e);
        }

        // Schedule the next recurring occurrence if this is a real scheduled alarm (not snooze or test)
        if (!isSnooze && !isTest && activityId > 0) {
            AlarmRecord stored = AlarmStore.getByActivityId(context, activityId);
            if (stored != null && stored.alarmEnabled && stored.active) {
                AlarmScheduler.scheduleAlarm(context, stored);
            }
        }
    }
}
