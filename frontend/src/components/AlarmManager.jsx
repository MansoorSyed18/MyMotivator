import React, { useState, useEffect, useRef } from 'react';
import api from '../services/api';
import { useAuth } from '../context/AuthContext';
import { startAlarmLoop, stopAlarmLoop, playSound } from '../services/alarmSoundService';
import { isNativeAlarmAvailable } from '../services/nativeAlarmService';
import { 
  Bell, 
  Volume2, 
  VolumeX, 
  Clock, 
  AlertTriangle, 
  Check, 
  ShieldAlert, 
  Sparkles,
  Info,
  X,
  ScanFace
} from 'lucide-react';

export default function AlarmManager() {
  const { user } = useAuth();
  const [activeAlarmTask, setActiveAlarmTask] = useState(null);
  const [snoozedTasks, setSnoozedTasks] = useState({}); // taskId -> triggerTimestamp
  const [notificationPermission, setNotificationPermission] = useState(() => {
    return typeof window !== 'undefined' && 'Notification' in window 
      ? Notification.permission 
      : 'unsupported';
  });
  const [showLimitationsModal, setShowLimitationsModal] = useState(false);

  // Request browser Notification permission explicitly upon user action
  const requestPermission = async () => {
    if (typeof window !== 'undefined' && 'Notification' in window) {
      try {
        const result = await Notification.requestPermission();
        setNotificationPermission(result);
      } catch (e) {
        console.error('Failed to request notification permission', e);
      }
    }
  };

  // Check today's tasks and evaluate alarm triggers (browser fallback ONLY; native Android uses AlarmManager)
  useEffect(() => {
    if (!user || isNativeAlarmAvailable()) return;

    let isMounted = true;

    const checkAlarms = async () => {
      try {
        const todayStr = new Date().toLocaleDateString('en-CA', { timeZone: 'Asia/Kolkata' });
        const res = await api.get(`/tasks?date=${todayStr}`);
        const tasks = res.data || [];

        // Current Kolkata time
        const now = new Date();
        const kolkataTimeStr = now.toLocaleTimeString('en-US', {
          timeZone: 'Asia/Kolkata',
          hour12: false,
          hour: '2-digit',
          minute: '2-digit',
          second: '2-digit'
        });
        const [kHour, kMin, kSec] = kolkataTimeStr.split(':').map(Number);
        const currentSecondsOfDay = kHour * 3600 + kMin * 60 + kSec;
        const currentTimestampMs = Date.now();

        // Retrieve already dismissed/triggered tasks for today
        const storageKey = `lifegrid_triggered_alarms_${todayStr}_${user.id}`;
        let triggeredMap = {};
        try {
          triggeredMap = JSON.parse(sessionStorage.getItem(storageKey) || sessionStorage.getItem(`dailytrack_triggered_alarms_${todayStr}_${user.id}`) || '{}');
        } catch (e) {}

        for (const task of tasks) {
          if (!task.alarmEnabled || task.status === 'COMPLETED' || task.status === 'LATE_COMPLETED') {
            continue;
          }

          // Check if snoozed
          if (snoozedTasks[task.id] && currentTimestampMs < snoozedTasks[task.id]) {
            continue;
          }

          if (triggeredMap[task.id] && !snoozedTasks[task.id]) {
            continue;
          }

          if (!task.scheduledStartTime) continue;

          // Parse start time (HH:MM or HH:MM:SS)
          const [sHour, sMin] = task.scheduledStartTime.split(':').map(Number);
          const startSeconds = sHour * 3600 + sMin * 60;
          const offsetSeconds = (task.alarmMinutesBefore || 0) * 60;
          const alarmTriggerSeconds = startSeconds - offsetSeconds;

          // Trigger if current time has reached trigger time within a 5-minute active window
          if (currentSecondsOfDay >= alarmTriggerSeconds && currentSecondsOfDay <= alarmTriggerSeconds + 300) {
            // Found active alarm!
            if (isMounted) {
              setActiveAlarmTask(task);
              startAlarmLoop(task.alarmSound || 'gentle_chime');

              // Dispatch browser notification if permitted
              if ('Notification' in window && Notification.permission === 'granted') {
                new Notification(`MyMotivator Alarm: ${task.title}`, {
                  body: `Scheduled for ${task.scheduledStartTime}. Time to begin your routine!`,
                  icon: '/favicon.ico'
                });
              }

              // Record as triggered in session
              triggeredMap[task.id] = true;
              sessionStorage.setItem(storageKey, JSON.stringify(triggeredMap));
              break;
            }
          }
        }
      } catch (err) {
        // Silent catch for background checker
      }
    };

    // Run check immediately and then every 20 seconds
    checkAlarms();
    const interval = setInterval(checkAlarms, 20000);

    return () => {
      isMounted = false;
      clearInterval(interval);
      stopAlarmLoop();
    };
  }, [user, snoozedTasks]);

  const handleStopAlarm = () => {
    stopAlarmLoop();
    setActiveAlarmTask(null);
  };

  const handleSnoozeAlarm = () => {
    stopAlarmLoop();
    if (activeAlarmTask) {
      const taskId = activeAlarmTask.id;
      // Snooze for 5 minutes (300,000 ms)
      const snoozeUntil = Date.now() + 5 * 60 * 1000;
      setSnoozedTasks((prev) => ({ ...prev, [taskId]: snoozeUntil }));
    }
    setActiveAlarmTask(null);
  };

  if (!user || isNativeAlarmAvailable()) return null;

  return (
    <>
      {/* Active Alarm Modal / Banner */}
      {activeAlarmTask && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-ink/40 backdrop-blur-sm">
          <div className="bg-surface border-2 border-warning rounded-3xl p-6 sm:p-8 max-w-md w-full shadow-2xl text-center space-y-5">
            <div className="w-16 h-16 rounded-full bg-warning-soft border border-warning-border flex items-center justify-center mx-auto text-warning">
              <Bell className="w-8 h-8" />
            </div>

            <div>
              <span className="text-[11px] font-bold uppercase tracking-wider text-warning bg-warning-soft border border-warning-border px-3 py-1 rounded-full">
                Scheduled Activity Alarm
              </span>
              <h2 className="text-xl font-bold text-ink mt-3">
                {activeAlarmTask.title}
              </h2>
              <div className="flex items-center justify-center gap-1.5 text-sm font-mono text-accent mt-1.5">
                <Clock className="w-4 h-4" />
                <span>{activeAlarmTask.scheduledStartTime?.substring(0, 5)} – {activeAlarmTask.scheduledEndTime?.substring(0, 5)}</span>
              </div>
              {activeAlarmTask.category && (
                <p className="text-xs text-ink-muted mt-1">{activeAlarmTask.category}</p>
              )}
            </div>

            <div className="grid grid-cols-2 gap-3">
              <button
                onClick={handleSnoozeAlarm}
                className="lg-btn-secondary py-2.5"
              >
                <Clock className="w-4 h-4 text-accent" />
                <span>Snooze (5 Min)</span>
              </button>

              <button
                onClick={handleStopAlarm}
                className="inline-flex items-center justify-center gap-2 py-2.5 px-4 bg-warning hover:bg-amber-600 text-white text-xs font-bold rounded-xl shadow-sm transition-colors"
              >
                <VolumeX className="w-4 h-4" />
                <span>Stop Alarm</span>
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Floating Permission Pill if notifications are not yet allowed */}
      {notificationPermission === 'default' && (
        <div
          className="fixed left-4 right-4 sm:left-auto sm:right-6 sm:w-[340px] z-50 bg-surface border border-borderSoft rounded-2xl p-3.5 shadow-cardHover flex items-center gap-3 text-xs"
          style={{ bottom: 'max(1rem, env(safe-area-inset-bottom))' }}
          role="status"
        >
          <div className="w-9 h-9 rounded-xl bg-warning-soft border border-warning-border text-warning flex items-center justify-center flex-shrink-0">
            <Volume2 className="w-4 h-4" />
          </div>
          <div className="flex-1 min-w-0">
            <p className="font-semibold text-ink leading-tight">Enable Browser Alarms</p>
            <p className="text-[11px] text-ink-muted leading-snug break-words mt-0.5">
              Allow notifications for scheduled tasks.
            </p>
          </div>
          <button
            type="button"
            onClick={requestPermission}
            className="lg-btn-primary h-8 px-3 flex-shrink-0"
          >
            Allow
          </button>
        </div>
      )}
    </>
  );
}
