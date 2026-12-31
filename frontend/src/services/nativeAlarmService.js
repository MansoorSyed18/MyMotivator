import { Capacitor, registerPlugin } from '@capacitor/core';
import { playSound as webPlaySound, stopAlarmLoop as webStopAlarmLoop } from './alarmSoundService';

const LifeGridAlarm = registerPlugin('LifeGridAlarm');

const CLOCK_SYNC_LOCAL_KEY = 'lifegrid_clock_sync_map';

export function isNativeAlarmAvailable() {
  try {
    return Capacitor.isNativePlatform() && Capacitor.getPlatform() === 'android';
  } catch {
    return false;
  }
}

export async function getAlarmPermissionStatus() {
  if (!isNativeAlarmAvailable()) {
    const browserPerm = typeof window !== 'undefined' && 'Notification' in window
      ? Notification.permission
      : 'unsupported';
    return {
      isNative: false,
      sdkInt: 0,
      notificationsGranted: browserPerm === 'granted',
      notificationStatus: browserPerm,
      exactAlarmsAllowed: false,
      fullScreenIntentAllowed: false,
      ignoringBatteryOptimizations: false,
      clockAppAvailable: false,
    };
  }
  return await LifeGridAlarm.getPermissionStatus();
}

export async function requestNotificationPermission() {
  if (!isNativeAlarmAvailable()) {
    if (typeof window !== 'undefined' && 'Notification' in window) {
      const res = await Notification.requestPermission();
      return { granted: res === 'granted', status: res };
    }
    return { granted: false, status: 'unsupported' };
  }
  return await LifeGridAlarm.requestNotificationPermission();
}

export async function openExactAlarmSettings() {
  if (!isNativeAlarmAvailable()) return { opened: false };
  return await LifeGridAlarm.openExactAlarmSettings();
}

export async function openFullScreenIntentSettings() {
  if (!isNativeAlarmAvailable()) return { opened: false };
  return await LifeGridAlarm.openFullScreenIntentSettings();
}

export async function openBatteryOptimizationSettings() {
  if (!isNativeAlarmAvailable()) return { opened: false };
  return await LifeGridAlarm.openBatteryOptimizationSettings();
}

export function normalizeActivityForNativeAlarm(activity) {
  return {
    activityId: Number(activity.id),
    title: String(activity.title || 'MyMotivator Activity'),
    category: String(activity.category || 'Routine'),
    scheduleType: String(activity.scheduleType || 'FIXED_WEEKLY'),
    daysOfWeek: String(activity.daysOfWeek || ''),
    startTime: String(activity.startTime || '09:00:00').substring(0, 8),
    endTime: String(activity.endTime || '10:00:00').substring(0, 8),
    startDate: activity.startDate || null,
    endDate: activity.endDate || null,
    alarmEnabled: Boolean(activity.alarmEnabled && activity.active !== false),
    alarmMinutesBefore: Number(activity.alarmMinutesBefore || 0),
    alarmSound: String(activity.alarmSound || 'gentle_chime'),
    alarmSnoozeMinutes: Number(activity.alarmSnoozeMinutes || 5),
    alarmVibrationEnabled: activity.alarmVibrationEnabled !== false,
    active: activity.active !== false,
  };
}

export async function syncActivitiesToNativeAlarms(activities = [], timezone = 'Asia/Kolkata') {
  if (!isNativeAlarmAvailable()) {
    return {
      isNative: false,
      status: 'WEB_MODE',
      scheduledCount: 0,
      exactCount: 0,
      inexactCount: 0,
      cancelledCount: 0,
      results: [],
    };
  }
  const normalized = (activities || [])
    .filter((a) => a && a.id != null)
    .map(normalizeActivityForNativeAlarm);
  return await LifeGridAlarm.syncActivities({
    activities: normalized,
    timezone,
  });
}

export async function scheduleSingleNativeAlarm(activity) {
  if (!isNativeAlarmAvailable()) {
    return { isNative: false, status: 'WEB_MODE' };
  }
  return await LifeGridAlarm.scheduleAlarm({
    alarm: normalizeActivityForNativeAlarm(activity),
    timezone: 'Asia/Kolkata',
  });
}

export async function cancelNativeAlarm(activityId) {
  if (!isNativeAlarmAvailable()) {
    return { isNative: false, status: 'WEB_MODE' };
  }
  return await LifeGridAlarm.cancelAlarm({ activityId: Number(activityId) });
}

export async function getScheduledNativeAlarms() {
  if (!isNativeAlarmAvailable()) {
    return { isNative: false, alarms: [] };
  }
  return await LifeGridAlarm.getScheduledAlarms();
}

export async function previewAlarmSound(sound = 'gentle_chime') {
  if (!isNativeAlarmAvailable()) {
    webPlaySound(sound);
    return { playing: true, mode: 'web' };
  }
  return await LifeGridAlarm.previewSound({ sound });
}

export async function stopAlarmPreview() {
  if (!isNativeAlarmAvailable()) {
    webStopAlarmLoop();
    return { stopped: true };
  }
  return await LifeGridAlarm.stopPreview();
}

export async function triggerTestAlarm({
  title = 'MyMotivator Test Alarm',
  sound = 'gentle_chime',
  snoozeMinutes = 5,
  vibrationEnabled = true,
  delaySeconds = 5,
} = {}) {
  if (!isNativeAlarmAvailable()) {
    webPlaySound(sound);
    return { isNative: false, status: 'WEB_PREVIEW_PLAYED', delaySeconds: 0 };
  }
  return await LifeGridAlarm.testAlarm({
    title,
    sound,
    snoozeMinutes: Number(snoozeMinutes || 5),
    vibrationEnabled: Boolean(vibrationEnabled),
    delaySeconds: Number(delaySeconds || 5),
  });
}

function readLocalClockMap() {
  try {
    return JSON.parse(localStorage.getItem(CLOCK_SYNC_LOCAL_KEY) || '{}');
  } catch {
    return {};
  }
}

function writeLocalClockMap(map) {
  try {
    localStorage.setItem(CLOCK_SYNC_LOCAL_KEY, JSON.stringify(map));
  } catch {
    // ignore storage errors
  }
}

/**
 * Calculates the exact trigger hour and minute taking alarmMinutesBefore
 * and midnight rollover into account.
 */
export function computeAlarmHourMinute(startTime, alarmMinutesBefore = 0) {
  const parts = String(startTime || '09:00').split(':').map(Number);
  const sHour = Number.isFinite(parts[0]) ? parts[0] : 9;
  const sMin = Number.isFinite(parts[1]) ? parts[1] : 0;
  let totalMin = sHour * 60 + sMin - Number(alarmMinutesBefore || 0);
  while (totalMin < 0) totalMin += 1440;
  totalMin = totalMin % 1440;
  return {
    hour: Math.floor(totalMin / 60),
    minute: totalMin % 60,
    rolledPreviousDay: sHour * 60 + sMin - Number(alarmMinutesBefore || 0) < 0,
  };
}

export async function addActivityToAndroidClockApp(activity) {
  if (!isNativeAlarmAvailable()) {
    return {
      ok: false,
      status: 'UNAVAILABLE_WEB',
      message: 'Android Clock app sync is only available inside the MyMotivator Android app.',
    };
  }

  const { hour, minute, rolledPreviousDay } = computeAlarmHourMinute(
    activity.startTime,
    activity.alarmMinutesBefore || 0
  );

  // Adjust daysOfWeek if alarm rolled back across midnight
  let daysOfWeek = String(activity.daysOfWeek || '');
  if (rolledPreviousDay && daysOfWeek && activity.scheduleType !== 'TEMPORARY') {
    const order = ['SUNDAY', 'MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY'];
    daysOfWeek = daysOfWeek
      .split(',')
      .map((d) => d.trim().toUpperCase())
      .map((d) => {
        const idx = order.indexOf(d);
        return idx === -1 ? null : order[(idx + 6) % 7];
      })
      .filter(Boolean)
      .join(',');
  }

  const result = await LifeGridAlarm.addToClockApp({
    activityId: Number(activity.id || 0),
    title: String(activity.title || 'MyMotivator Activity'),
    hour,
    minute,
    daysOfWeek: activity.scheduleType === 'TEMPORARY' ? '' : daysOfWeek,
    vibrationEnabled: activity.alarmVibrationEnabled !== false,
    skipUi: false, // Always user-controlled confirmation to prevent silent duplicates
  });

  if (result && result.activityId) {
    const map = readLocalClockMap();
    map[String(result.activityId)] = {
      status: result.status,
      hour,
      minute,
      requestedAt: new Date().toISOString(),
      message: result.message,
    };
    writeLocalClockMap(map);
  }

  return result;
}

export async function getClockSyncStatusMap() {
  if (!isNativeAlarmAvailable()) {
    return readLocalClockMap();
  }
  try {
    const res = await LifeGridAlarm.getClockSyncStatus();
    return res?.statuses || readLocalClockMap();
  } catch {
    return readLocalClockMap();
  }
}

export function clearClockSyncStatus(activityId) {
  const map = readLocalClockMap();
  delete map[String(activityId)];
  writeLocalClockMap(map);
}
