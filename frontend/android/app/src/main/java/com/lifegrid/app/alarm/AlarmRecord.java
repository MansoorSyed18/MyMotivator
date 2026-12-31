package com.lifegrid.app.alarm;

import org.json.JSONException;
import org.json.JSONObject;

public class AlarmRecord {
    public long activityId;
    public String title;
    public String category;
    public String scheduleType;
    public String daysOfWeek;
    public String startTime; // HH:mm:ss
    public String endTime;   // HH:mm:ss
    public String startDate; // yyyy-MM-dd or null
    public String endDate;   // yyyy-MM-dd or null
    public boolean alarmEnabled;
    public int alarmMinutesBefore;
    public String alarmSound;
    public int alarmSnoozeMinutes;
    public boolean alarmVibrationEnabled;
    public boolean active;
    public long nextTriggerEpochMs;
    public String scheduleStatus; // SCHEDULED_EXACT, SCHEDULED_INEXACT, PERMISSION_REQUIRED, EXPIRED, CANCELLED
    public String timezone;

    public AlarmRecord() {
        this.alarmSound = "gentle_chime";
        this.alarmSnoozeMinutes = 5;
        this.alarmVibrationEnabled = true;
        this.active = true;
        this.timezone = "Asia/Kolkata";
        this.scheduleStatus = "PENDING";
    }

    public JSONObject toJson() throws JSONException {
        JSONObject obj = new JSONObject();
        obj.put("activityId", activityId);
        obj.put("title", title != null ? title : "LifeGrid Activity");
        obj.put("category", category != null ? category : "Routine");
        obj.put("scheduleType", scheduleType != null ? scheduleType : "FIXED_WEEKLY");
        obj.put("daysOfWeek", daysOfWeek != null ? daysOfWeek : "");
        obj.put("startTime", startTime != null ? startTime : "09:00:00");
        obj.put("endTime", endTime != null ? endTime : "10:00:00");
        if (startDate != null && !startDate.isEmpty()) obj.put("startDate", startDate);
        if (endDate != null && !endDate.isEmpty()) obj.put("endDate", endDate);
        obj.put("alarmEnabled", alarmEnabled);
        obj.put("alarmMinutesBefore", alarmMinutesBefore);
        obj.put("alarmSound", alarmSound != null ? alarmSound : "gentle_chime");
        obj.put("alarmSnoozeMinutes", alarmSnoozeMinutes > 0 ? alarmSnoozeMinutes : 5);
        obj.put("alarmVibrationEnabled", alarmVibrationEnabled);
        obj.put("active", active);
        obj.put("nextTriggerEpochMs", nextTriggerEpochMs);
        obj.put("scheduleStatus", scheduleStatus != null ? scheduleStatus : "PENDING");
        obj.put("timezone", timezone != null ? timezone : "Asia/Kolkata");
        return obj;
    }

    public static AlarmRecord fromJson(JSONObject obj) {
        AlarmRecord r = new AlarmRecord();
        r.activityId = obj.optLong("activityId", 0);
        r.title = obj.optString("title", "LifeGrid Activity");
        r.category = obj.optString("category", "Routine");
        r.scheduleType = obj.optString("scheduleType", "FIXED_WEEKLY");
        r.daysOfWeek = obj.optString("daysOfWeek", "");
        r.startTime = obj.optString("startTime", "09:00:00");
        r.endTime = obj.optString("endTime", "10:00:00");
        String sd = obj.optString("startDate", "");
        String ed = obj.optString("endDate", "");
        r.startDate = (sd.isEmpty() || "null".equals(sd)) ? null : sd;
        r.endDate = (ed.isEmpty() || "null".equals(ed)) ? null : ed;
        r.alarmEnabled = obj.optBoolean("alarmEnabled", false);
        r.alarmMinutesBefore = Math.max(0, obj.optInt("alarmMinutesBefore", 0));
        r.alarmSound = obj.optString("alarmSound", "gentle_chime");
        if (r.alarmSound.isEmpty() || "null".equals(r.alarmSound)) r.alarmSound = "gentle_chime";
        r.alarmSnoozeMinutes = Math.max(1, obj.optInt("alarmSnoozeMinutes", 5));
        r.alarmVibrationEnabled = obj.optBoolean("alarmVibrationEnabled", true);
        r.active = obj.optBoolean("active", true);
        r.nextTriggerEpochMs = obj.optLong("nextTriggerEpochMs", 0);
        r.scheduleStatus = obj.optString("scheduleStatus", "PENDING");
        r.timezone = obj.optString("timezone", "Asia/Kolkata");
        if (r.timezone.isEmpty() || "null".equals(r.timezone)) r.timezone = "Asia/Kolkata";
        return r;
    }
}
