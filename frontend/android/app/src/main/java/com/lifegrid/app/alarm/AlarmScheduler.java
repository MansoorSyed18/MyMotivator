package com.lifegrid.app.alarm;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import com.lifegrid.app.MainActivity;

import java.util.Calendar;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.TimeZone;

public class AlarmScheduler {
    private static final String TAG = "LifeGridAlarmScheduler";
    public static final String DEFAULT_TIMEZONE = "Asia/Kolkata";

    public static final long TEST_ACTIVITY_ID = 999001L;

    public static final String EXTRA_ACTIVITY_ID = "extra_activity_id";
    public static final String EXTRA_TITLE = "extra_title";
    public static final String EXTRA_CATEGORY = "extra_category";
    public static final String EXTRA_START_TIME = "extra_start_time";
    public static final String EXTRA_END_TIME = "extra_end_time";
    public static final String EXTRA_SOUND = "extra_sound";
    public static final String EXTRA_SNOOZE_MINUTES = "extra_snooze_minutes";
    public static final String EXTRA_VIBRATE = "extra_vibrate";
    public static final String EXTRA_IS_SNOOZE = "extra_is_snooze";
    public static final String EXTRA_IS_TEST = "extra_is_test";
    public static final String EXTRA_TIMEZONE = "extra_timezone";

    public static int requestCodeForActivity(long activityId) {
        long safe = Math.abs(activityId % 100000000L);
        return (int) (safe * 10 + 1);
    }

    public static int requestCodeForSnooze(long activityId) {
        long safe = Math.abs(activityId % 100000000L);
        return (int) (safe * 10 + 2);
    }

    public static boolean canScheduleExactAlarms(Context context) {
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return false;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            return am.canScheduleExactAlarms();
        }
        return true;
    }

    /**
     * Computes the next future trigger epoch ms for an activity alarm in Asia/Kolkata timezone.
     * Handles FIXED_WEEKLY, CUSTOMIZABLE, TEMPORARY date ranges, lead time, and midnight rollover.
     */
    public static long computeNextTriggerEpochMs(AlarmRecord record, long nowMs) {
        if (!record.alarmEnabled || !record.active) {
            return 0L;
        }

        TimeZone tz = TimeZone.getTimeZone(record.timezone != null && !record.timezone.isEmpty() ? record.timezone : DEFAULT_TIMEZONE);

        int[] startHm = parseHourMinute(record.startTime);
        int startHour = startHm[0];
        int startMinute = startHm[1];

        Set<Integer> allowedDays = parseDaysOfWeek(record.daysOfWeek, record.scheduleType);
        boolean isTemporary = "TEMPORARY".equalsIgnoreCase(record.scheduleType);

        int[] startDateYmd = parseDateYmd(record.startDate);
        int[] endDateYmd = parseDateYmd(record.endDate);

        // Search up to 370 days ahead so yearly/temporary date windows are covered safely
        Calendar base = Calendar.getInstance(tz);
        base.setTimeInMillis(nowMs);

        for (int dayOffset = 0; dayOffset <= 370; dayOffset++) {
            Calendar occCal = (Calendar) base.clone();
            occCal.add(Calendar.DAY_OF_YEAR, dayOffset);
            occCal.set(Calendar.HOUR_OF_DAY, startHour);
            occCal.set(Calendar.MINUTE, startMinute);
            occCal.set(Calendar.SECOND, 0);
            occCal.set(Calendar.MILLISECOND, 0);

            int occYmd = toYmdInt(occCal);

            if (startDateYmd != null && occYmd < toYmdInt(startDateYmd)) {
                continue;
            }
            if (endDateYmd != null && occYmd > toYmdInt(endDateYmd)) {
                break; // Past temporary/end date
            }

            if (!isTemporary && !allowedDays.isEmpty()) {
                int dow = occCal.get(Calendar.DAY_OF_WEEK);
                if (!allowedDays.contains(dow)) {
                    continue;
                }
            }

            // Apply lead time (handles midnight rollover naturally via Calendar.add)
            long triggerMs = occCal.getTimeInMillis() - (record.alarmMinutesBefore * 60_000L);
            if (triggerMs > nowMs + 1000L) {
                return triggerMs;
            }
        }
        return 0L;
    }

    public static String scheduleAlarm(Context context, AlarmRecord record) {
        cancelAlarm(context, record.activityId, false);

        if (!record.alarmEnabled || !record.active) {
            record.nextTriggerEpochMs = 0L;
            record.scheduleStatus = "CANCELLED";
            AlarmStore.upsert(context, record);
            return "CANCELLED";
        }

        long triggerMs = computeNextTriggerEpochMs(record, System.currentTimeMillis());
        if (triggerMs <= 0L) {
            record.nextTriggerEpochMs = 0L;
            record.scheduleStatus = "EXPIRED";
            AlarmStore.upsert(context, record);
            return "EXPIRED";
        }

        record.nextTriggerEpochMs = triggerMs;
        Intent intent = buildReceiverIntent(context, record, false, false);
        int reqCode = requestCodeForActivity(record.activityId);
        String status = scheduleInternal(context, triggerMs, reqCode, intent);
        record.scheduleStatus = status;
        AlarmStore.upsert(context, record);
        Log.i(TAG, "Alarm activityId=" + record.activityId + " (" + record.title + ") status=" + status + " triggerMs=" + triggerMs);
        return status;
    }

    public static String scheduleSnooze(Context context, long activityId, String title, String category,
                                        String startTime, String endTime, String sound,
                                        int snoozeMinutes, boolean vibrate, String timezone) {
        int safeSnooze = Math.max(1, snoozeMinutes);
        long triggerMs = System.currentTimeMillis() + safeSnooze * 60_000L;

        AlarmRecord temp = new AlarmRecord();
        temp.activityId = activityId;
        temp.title = title;
        temp.category = category;
        temp.startTime = startTime;
        temp.endTime = endTime;
        temp.alarmSound = sound;
        temp.alarmSnoozeMinutes = safeSnooze;
        temp.alarmVibrationEnabled = vibrate;
        temp.timezone = timezone != null ? timezone : DEFAULT_TIMEZONE;

        Intent intent = buildReceiverIntent(context, temp, true, false);
        int reqCode = requestCodeForSnooze(activityId);
        // Cancel existing snooze for this activity to prevent duplicates
        cancelPendingIntent(context, reqCode, intent);
        String status = scheduleInternal(context, triggerMs, reqCode, intent);
        Log.i(TAG, "Snooze scheduled for activityId=" + activityId + " in " + safeSnooze + "m (" + status + ")");
        return status;
    }

    public static String scheduleTestAlarm(Context context, String title, String sound,
                                           int snoozeMinutes, boolean vibrate, int delaySeconds) {
        int safeDelay = Math.max(2, Math.min(300, delaySeconds));
        long triggerMs = System.currentTimeMillis() + safeDelay * 1000L;

        AlarmRecord temp = new AlarmRecord();
        temp.activityId = TEST_ACTIVITY_ID;
        temp.title = title != null && !title.isEmpty() ? title : "LifeGrid Test Alarm";
        temp.category = "Diagnostic Test";
        temp.startTime = "NOW";
        temp.endTime = "";
        temp.alarmSound = sound != null ? sound : "gentle_chime";
        temp.alarmSnoozeMinutes = Math.max(1, snoozeMinutes);
        temp.alarmVibrationEnabled = vibrate;
        temp.timezone = DEFAULT_TIMEZONE;

        Intent intent = buildReceiverIntent(context, temp, false, true);
        int reqCode = requestCodeForActivity(TEST_ACTIVITY_ID);
        cancelPendingIntent(context, reqCode, intent);
        return scheduleInternal(context, triggerMs, reqCode, intent);
    }

    private static String scheduleInternal(Context context, long triggerMs, int requestCode, Intent intent) {
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (am == null) {
            return "PERMISSION_REQUIRED";
        }

        int flags = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
        PendingIntent pi = PendingIntent.getBroadcast(context, requestCode, intent, flags);

        boolean exactAllowed = canScheduleExactAlarms(context);
        if (exactAllowed) {
            try {
                Intent showIntent = new Intent(context, MainActivity.class);
                showIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                PendingIntent showPi = PendingIntent.getActivity(context, requestCode, showIntent, flags);
                AlarmManager.AlarmClockInfo info = new AlarmManager.AlarmClockInfo(triggerMs, showPi);
                am.setAlarmClock(info, pi);
                return "SCHEDULED_EXACT";
            } catch (SecurityException se) {
                Log.w(TAG, "Exact alarm blocked by system, falling back to inexact", se);
            }
        }

        // Honest fallback: inexact scheduling that still wakes from Doze when permitted
        try {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMs, pi);
            return "SCHEDULED_INEXACT";
        } catch (Exception e) {
            Log.e(TAG, "Failed to schedule even inexact alarm", e);
            return "PERMISSION_REQUIRED";
        }
    }

    public static void cancelAlarm(Context context, long activityId, boolean removeFromStore) {
        Intent dummy = new Intent(context, AlarmReceiver.class);
        cancelPendingIntent(context, requestCodeForActivity(activityId), dummy);
        cancelPendingIntent(context, requestCodeForSnooze(activityId), dummy);
        if (removeFromStore) {
            AlarmStore.remove(context, activityId);
        }
    }

    private static void cancelPendingIntent(Context context, int requestCode, Intent intent) {
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        int flags = PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE;
        PendingIntent existing = PendingIntent.getBroadcast(context, requestCode, intent, flags);
        if (existing != null) {
            am.cancel(existing);
            existing.cancel();
        }
    }

    private static Intent buildReceiverIntent(Context context, AlarmRecord r, boolean isSnooze, boolean isTest) {
        Intent i = new Intent(context, AlarmReceiver.class);
        i.setAction("com.lifegrid.app.ACTION_ALARM_TRIGGER");
        i.putExtra(EXTRA_ACTIVITY_ID, r.activityId);
        i.putExtra(EXTRA_TITLE, r.title);
        i.putExtra(EXTRA_CATEGORY, r.category);
        i.putExtra(EXTRA_START_TIME, r.startTime);
        i.putExtra(EXTRA_END_TIME, r.endTime);
        i.putExtra(EXTRA_SOUND, r.alarmSound);
        i.putExtra(EXTRA_SNOOZE_MINUTES, r.alarmSnoozeMinutes);
        i.putExtra(EXTRA_VIBRATE, r.alarmVibrationEnabled);
        i.putExtra(EXTRA_IS_SNOOZE, isSnooze);
        i.putExtra(EXTRA_IS_TEST, isTest);
        i.putExtra(EXTRA_TIMEZONE, r.timezone != null ? r.timezone : DEFAULT_TIMEZONE);
        return i;
    }

    public static int[] parseHourMinute(String timeStr) {
        int h = 9, m = 0;
        if (timeStr != null && !timeStr.isEmpty()) {
            String[] parts = timeStr.split(":");
            try {
                if (parts.length >= 1) h = Math.max(0, Math.min(23, Integer.parseInt(parts[0].trim())));
                if (parts.length >= 2) m = Math.max(0, Math.min(59, Integer.parseInt(parts[1].trim())));
            } catch (NumberFormatException ignored) {
            }
        }
        return new int[]{h, m};
    }

    private static int[] parseDateYmd(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty() || "null".equals(dateStr)) return null;
        String[] parts = dateStr.trim().split("-");
        if (parts.length != 3) return null;
        try {
            return new int[]{Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), Integer.parseInt(parts[2])};
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static int toYmdInt(Calendar c) {
        return c.get(Calendar.YEAR) * 10000 + (c.get(Calendar.MONTH) + 1) * 100 + c.get(Calendar.DAY_OF_MONTH);
    }

    private static int toYmdInt(int[] ymd) {
        return ymd[0] * 10000 + ymd[1] * 100 + ymd[2];
    }

    private static Set<Integer> parseDaysOfWeek(String daysCsv, String scheduleType) {
        Set<Integer> set = new HashSet<>();
        if (daysCsv == null || daysCsv.trim().isEmpty()) {
            if ("FIXED_WEEKLY".equalsIgnoreCase(scheduleType)) {
                // Every day
                for (int d = Calendar.SUNDAY; d <= Calendar.SATURDAY; d++) set.add(d);
            }
            return set;
        }
        String[] tokens = daysCsv.split(",");
        for (String t : tokens) {
            String upper = t.trim().toUpperCase(Locale.ROOT);
            switch (upper) {
                case "MONDAY": case "MON": set.add(Calendar.MONDAY); break;
                case "TUESDAY": case "TUE": set.add(Calendar.TUESDAY); break;
                case "WEDNESDAY": case "WED": set.add(Calendar.WEDNESDAY); break;
                case "THURSDAY": case "THU": set.add(Calendar.THURSDAY); break;
                case "FRIDAY": case "FRI": set.add(Calendar.FRIDAY); break;
                case "SATURDAY": case "SAT": set.add(Calendar.SATURDAY); break;
                case "SUNDAY": case "SUN": set.add(Calendar.SUNDAY); break;
            }
        }
        return set;
    }

    public static void rescheduleAllFromStore(Context context) {
        for (AlarmRecord r : AlarmStore.getAll(context)) {
            if (r.alarmEnabled && r.active) {
                scheduleAlarm(context, r);
            }
        }
    }
}
