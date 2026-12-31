package com.lifegrid.app.alarm;

import android.content.Context;
import android.content.Intent;
import android.provider.AlarmClock;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class ClockAppSync {

    public static boolean isClockAppAvailable(Context context) {
        Intent test = new Intent(AlarmClock.ACTION_SET_ALARM);
        return test.resolveActivity(context.getPackageManager()) != null;
    }

    public static class ClockSyncResult {
        public boolean ok;
        public String status; // REQUESTED, UNAVAILABLE, ERROR
        public String message;

        public ClockSyncResult(boolean ok, String status, String message) {
            this.ok = ok;
            this.status = status;
            this.message = message;
        }
    }

    public static ClockSyncResult requestClockAlarm(Context context, long activityId, String title,
                                                    int hour, int minute, String daysOfWeekCsv,
                                                    boolean vibrate, boolean skipUi) {
        if (!isClockAppAvailable(context)) {
            String msg = "No compatible Android Clock app found on this device. LifeGrid Native Alarm remains active.";
            AlarmStore.setClockSyncStatus(context, activityId, "UNAVAILABLE", hour, minute, msg);
            return new ClockSyncResult(false, "UNAVAILABLE", msg);
        }

        try {
            Intent intent = new Intent(AlarmClock.ACTION_SET_ALARM);
            intent.putExtra(AlarmClock.EXTRA_MESSAGE, "LifeGrid: " + (title != null ? title : "Activity"));
            intent.putExtra(AlarmClock.EXTRA_HOUR, Math.max(0, Math.min(23, hour)));
            intent.putExtra(AlarmClock.EXTRA_MINUTES, Math.max(0, Math.min(59, minute)));
            intent.putExtra(AlarmClock.EXTRA_VIBRATE, vibrate);
            // Always show Clock confirmation UI by default so user avoids accidental duplicates
            intent.putExtra(AlarmClock.EXTRA_SKIP_UI, skipUi);

            ArrayList<Integer> alarmDays = parseCalendarDays(daysOfWeekCsv);
            if (!alarmDays.isEmpty()) {
                intent.putExtra(AlarmClock.EXTRA_DAYS, alarmDays);
            }

            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);

            String msg = String.format(Locale.US,
                    "Clock app alarm creation requested for %02d:%02d. Confirm or cancel in your Clock app (Android does not allow automatic deletion/editing afterwards).",
                    hour, minute);
            AlarmStore.setClockSyncStatus(context, activityId, "REQUESTED", hour, minute, msg);
            return new ClockSyncResult(true, "REQUESTED", msg);
        } catch (Exception e) {
            String msg = "Could not launch the default Clock app: " + e.getMessage();
            AlarmStore.setClockSyncStatus(context, activityId, "ERROR", hour, minute, msg);
            return new ClockSyncResult(false, "ERROR", msg);
        }
    }

    private static ArrayList<Integer> parseCalendarDays(String daysCsv) {
        ArrayList<Integer> list = new ArrayList<>();
        if (daysCsv == null || daysCsv.trim().isEmpty()) {
            return list;
        }
        String[] parts = daysCsv.split(",");
        for (String p : parts) {
            String d = p.trim().toUpperCase(Locale.ROOT);
            switch (d) {
                case "SUNDAY": case "SUN": list.add(Calendar.SUNDAY); break;
                case "MONDAY": case "MON": list.add(Calendar.MONDAY); break;
                case "TUESDAY": case "TUE": list.add(Calendar.TUESDAY); break;
                case "WEDNESDAY": case "WED": list.add(Calendar.WEDNESDAY); break;
                case "THURSDAY": case "THU": list.add(Calendar.THURSDAY); break;
                case "FRIDAY": case "FRI": list.add(Calendar.FRIDAY); break;
                case "SATURDAY": case "SAT": list.add(Calendar.SATURDAY); break;
            }
        }
        return list;
    }
}
