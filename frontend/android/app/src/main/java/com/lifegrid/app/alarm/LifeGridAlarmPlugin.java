package com.lifegrid.app.alarm;

import android.Manifest;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.PowerManager;
import android.provider.Settings;

import androidx.core.content.ContextCompat;

import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import com.getcapacitor.PermissionState;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.getcapacitor.annotation.Permission;
import com.getcapacitor.annotation.PermissionCallback;

import org.json.JSONObject;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@CapacitorPlugin(
        name = "LifeGridAlarm",
        permissions = {
                @Permission(
                        alias = "notifications",
                        strings = {Manifest.permission.POST_NOTIFICATIONS}
                )
        }
)
public class LifeGridAlarmPlugin extends Plugin {

    @PluginMethod
    public void getPermissionStatus(PluginCall call) {
        Context ctx = getContext();
        boolean notifGranted = true;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifGranted = ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS)
                    == PackageManager.PERMISSION_GRANTED;
        }

        boolean exactAllowed = AlarmScheduler.canScheduleExactAlarms(ctx);

        boolean fullScreenAllowed = true;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
            fullScreenAllowed = nm != null && nm.canUseFullScreenIntent();
        }

        boolean ignoringBattery = true;
        PowerManager pm = (PowerManager) ctx.getSystemService(Context.POWER_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && pm != null) {
            ignoringBattery = pm.isIgnoringBatteryOptimizations(ctx.getPackageName());
        }

        JSObject ret = new JSObject();
        ret.put("isNative", true);
        ret.put("sdkInt", Build.VERSION.SDK_INT);
        ret.put("notificationsGranted", notifGranted);
        ret.put("notificationStatus", notifGranted ? "granted" : "prompt");
        ret.put("exactAlarmsAllowed", exactAllowed);
        ret.put("fullScreenIntentAllowed", fullScreenAllowed);
        ret.put("ignoringBatteryOptimizations", ignoringBattery);
        ret.put("clockAppAvailable", ClockAppSync.isClockAppAvailable(ctx));
        call.resolve(ret);
    }

    @PluginMethod
    public void requestNotificationPermission(PluginCall call) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            JSObject ret = new JSObject();
            ret.put("granted", true);
            ret.put("status", "granted");
            call.resolve(ret);
            return;
        }
        if (getPermissionState("notifications") == PermissionState.GRANTED) {
            JSObject ret = new JSObject();
            ret.put("granted", true);
            ret.put("status", "granted");
            call.resolve(ret);
            return;
        }
        requestPermissionForAlias("notifications", call, "notificationPermissionCallback");
    }

    @PermissionCallback
    private void notificationPermissionCallback(PluginCall call) {
        boolean granted = getPermissionState("notifications") == PermissionState.GRANTED;
        JSObject ret = new JSObject();
        ret.put("granted", granted);
        ret.put("status", granted ? "granted" : "denied");
        call.resolve(ret);
    }

    @PluginMethod
    public void openExactAlarmSettings(PluginCall call) {
        Context ctx = getContext();
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Intent i = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                i.setData(Uri.parse("package:" + ctx.getPackageName()));
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                ctx.startActivity(i);
                call.resolve(new JSObject().put("opened", true));
                return;
            }
            call.resolve(new JSObject().put("opened", false).put("reason", "Not required below Android 12"));
        } catch (Exception e) {
            call.resolve(new JSObject().put("opened", false).put("reason", e.getMessage()));
        }
    }

    @PluginMethod
    public void openFullScreenIntentSettings(PluginCall call) {
        Context ctx = getContext();
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                Intent i = new Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT);
                i.setData(Uri.parse("package:" + ctx.getPackageName()));
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                ctx.startActivity(i);
                call.resolve(new JSObject().put("opened", true));
                return;
            }
            call.resolve(new JSObject().put("opened", false).put("reason", "Not required below Android 14"));
        } catch (Exception e) {
            call.resolve(new JSObject().put("opened", false).put("reason", e.getMessage()));
        }
    }

    @PluginMethod
    public void openBatteryOptimizationSettings(PluginCall call) {
        Context ctx = getContext();
        try {
            Intent i = new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(i);
            call.resolve(new JSObject().put("opened", true));
        } catch (Exception e) {
            call.resolve(new JSObject().put("opened", false).put("reason", e.getMessage()));
        }
    }

    @PluginMethod
    public void syncActivities(PluginCall call) {
        Context ctx = getContext();
        JSArray activities = call.getArray("activities");
        String timezone = call.getString("timezone", AlarmScheduler.DEFAULT_TIMEZONE);

        Set<Long> incomingIds = new HashSet<>();
        int scheduledCount = 0;
        int exactCount = 0;
        int inexactCount = 0;
        int cancelledCount = 0;
        JSArray results = new JSArray();

        if (activities != null) {
            for (int i = 0; i < activities.length(); i++) {
                try {
                    JSONObject obj = activities.getJSONObject(i);
                    AlarmRecord r = AlarmRecord.fromJson(obj);
                    r.timezone = timezone;
                    if (r.activityId <= 0) continue;
                    incomingIds.add(r.activityId);

                    if (r.alarmEnabled && r.active) {
                        String status = AlarmScheduler.scheduleAlarm(ctx, r);
                        if ("SCHEDULED_EXACT".equals(status)) {
                            exactCount++;
                            scheduledCount++;
                        } else if ("SCHEDULED_INEXACT".equals(status)) {
                            inexactCount++;
                            scheduledCount++;
                        }
                        results.put(r.toJson());
                    } else {
                        AlarmScheduler.cancelAlarm(ctx, r.activityId, true);
                        cancelledCount++;
                    }
                } catch (Exception ignored) {
                }
            }
        }

        // Cancel & remove obsolete stored alarms no longer in active list
        List<AlarmRecord> existing = AlarmStore.getAll(ctx);
        for (AlarmRecord old : existing) {
            if (!incomingIds.contains(old.activityId)) {
                AlarmScheduler.cancelAlarm(ctx, old.activityId, true);
                cancelledCount++;
            }
        }

        JSObject ret = new JSObject();
        ret.put("isNative", true);
        ret.put("status", inexactCount > 0 ? "SYNCED_WITH_INEXACT_FALLBACK" : "SYNCED");
        ret.put("scheduledCount", scheduledCount);
        ret.put("exactCount", exactCount);
        ret.put("inexactCount", inexactCount);
        ret.put("cancelledCount", cancelledCount);
        ret.put("results", results);
        call.resolve(ret);
    }

    @PluginMethod
    public void scheduleAlarm(PluginCall call) {
        JSObject alarmObj = call.getObject("alarm");
        if (alarmObj == null) {
            call.reject("alarm object is required");
            return;
        }
        String timezone = call.getString("timezone", AlarmScheduler.DEFAULT_TIMEZONE);
        AlarmRecord r = AlarmRecord.fromJson(alarmObj);
        r.timezone = timezone;
        String status = AlarmScheduler.scheduleAlarm(getContext(), r);
        try {
            call.resolve(new JSObject(r.toJson().toString()));
        } catch (Exception e) {
            call.resolve(new JSObject().put("scheduleStatus", status));
        }
    }

    @PluginMethod
    public void cancelAlarm(PluginCall call) {
        long activityId = call.getLong("activityId", 0L);
        if (activityId > 0) {
            AlarmScheduler.cancelAlarm(getContext(), activityId, true);
        }
        call.resolve(new JSObject().put("status", "CANCELLED").put("activityId", activityId));
    }

    @PluginMethod
    public void getScheduledAlarms(PluginCall call) {
        List<AlarmRecord> list = AlarmStore.getAll(getContext());
        JSArray arr = new JSArray();
        for (AlarmRecord r : list) {
            try {
                arr.put(r.toJson());
            } catch (Exception ignored) {
            }
        }
        call.resolve(new JSObject().put("isNative", true).put("alarms", arr));
    }

    @PluginMethod
    public void previewSound(PluginCall call) {
        String sound = call.getString("sound", "gentle_chime");
        AlarmSoundPlayer.playPreview(getContext(), sound);
        call.resolve(new JSObject().put("playing", true).put("sound", sound));
    }

    @PluginMethod
    public void stopPreview(PluginCall call) {
        AlarmSoundPlayer.stopAll();
        call.resolve(new JSObject().put("stopped", true));
    }

    @PluginMethod
    public void testAlarm(PluginCall call) {
        String title = call.getString("title", "LifeGrid Test Alarm");
        String sound = call.getString("sound", "gentle_chime");
        int snoozeMinutes = call.getInt("snoozeMinutes", 5);
        boolean vibrate = call.getBoolean("vibrationEnabled", true);
        int delaySeconds = call.getInt("delaySeconds", 5);

        String status = AlarmScheduler.scheduleTestAlarm(getContext(), title, sound, snoozeMinutes, vibrate, delaySeconds);
        JSObject ret = new JSObject();
        ret.put("isNative", true);
        ret.put("status", status);
        ret.put("delaySeconds", delaySeconds);
        call.resolve(ret);
    }

    @PluginMethod
    public void addToClockApp(PluginCall call) {
        long activityId = call.getLong("activityId", 0L);
        String title = call.getString("title", "LifeGrid Activity");
        int hour = call.getInt("hour", 9);
        int minute = call.getInt("minute", 0);
        String daysOfWeek = call.getString("daysOfWeek", "");
        boolean vibrate = call.getBoolean("vibrationEnabled", true);
        boolean skipUi = call.getBoolean("skipUi", false);

        ClockAppSync.ClockSyncResult result = ClockAppSync.requestClockAlarm(
                getContext(), activityId, title, hour, minute, daysOfWeek, vibrate, skipUi
        );

        JSObject ret = new JSObject();
        ret.put("ok", result.ok);
        ret.put("activityId", activityId);
        ret.put("status", result.status);
        ret.put("message", result.message);
        call.resolve(ret);
    }

    @PluginMethod
    public void getClockSyncStatus(PluginCall call) {
        JSONObject map = AlarmStore.getClockSyncMap(getContext());
        JSObject ret = new JSObject();
        try {
            ret.put("statuses", new JSObject(map.toString()));
        } catch (Exception e) {
            ret.put("statuses", new JSObject());
        }
        call.resolve(ret);
    }
}
