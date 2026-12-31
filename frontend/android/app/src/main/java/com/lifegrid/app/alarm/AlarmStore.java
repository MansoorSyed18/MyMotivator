package com.lifegrid.app.alarm;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class AlarmStore {
    private static final String PREFS_NAME = "lifegrid_native_alarms";
    private static final String KEY_ALARMS = "alarms_json_array";
    private static final String KEY_CLOCK_SYNC = "clock_sync_map";

    private static SharedPreferences getPrefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static synchronized List<AlarmRecord> getAll(Context context) {
        List<AlarmRecord> list = new ArrayList<>();
        String raw = getPrefs(context).getString(KEY_ALARMS, "[]");
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.optJSONObject(i);
                if (obj != null) {
                    list.add(AlarmRecord.fromJson(obj));
                }
            }
        } catch (Exception ignored) {
        }
        return list;
    }

    public static synchronized AlarmRecord getByActivityId(Context context, long activityId) {
        for (AlarmRecord r : getAll(context)) {
            if (r.activityId == activityId) {
                return r;
            }
        }
        return null;
    }

    public static synchronized void saveAll(Context context, List<AlarmRecord> records) {
        JSONArray arr = new JSONArray();
        for (AlarmRecord r : records) {
            try {
                arr.put(r.toJson());
            } catch (Exception ignored) {
            }
        }
        getPrefs(context).edit().putString(KEY_ALARMS, arr.toString()).apply();
    }

    public static synchronized void upsert(Context context, AlarmRecord record) {
        List<AlarmRecord> list = getAll(context);
        boolean updated = false;
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).activityId == record.activityId) {
                list.set(i, record);
                updated = true;
                break;
            }
        }
        if (!updated) {
            list.add(record);
        }
        saveAll(context, list);
    }

    public static synchronized void remove(Context context, long activityId) {
        List<AlarmRecord> list = getAll(context);
        List<AlarmRecord> filtered = new ArrayList<>();
        for (AlarmRecord r : list) {
            if (r.activityId != activityId) {
                filtered.add(r);
            }
        }
        saveAll(context, filtered);
    }

    public static synchronized void setClockSyncStatus(Context context, long activityId, String status, int hour, int minute, String message) {
        JSONObject map = getClockSyncMap(context);
        try {
            JSONObject entry = new JSONObject();
            entry.put("activityId", activityId);
            entry.put("status", status);
            entry.put("hour", hour);
            entry.put("minute", minute);
            entry.put("message", message);
            entry.put("requestedAtEpochMs", System.currentTimeMillis());
            map.put(String.valueOf(activityId), entry);
            getPrefs(context).edit().putString(KEY_CLOCK_SYNC, map.toString()).apply();
        } catch (Exception ignored) {
        }
    }

    public static synchronized JSONObject getClockSyncMap(Context context) {
        String raw = getPrefs(context).getString(KEY_CLOCK_SYNC, "{}");
        try {
            return new JSONObject(raw);
        } catch (Exception e) {
            return new JSONObject();
        }
    }
}
