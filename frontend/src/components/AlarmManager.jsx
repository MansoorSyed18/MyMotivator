import React, { useState, useEffect, useRef } from 'react';
import api from '../services/api';
import { useAuth } from '../context/AuthContext';
import { startAlarmLoop, stopAlarmLoop, playSound } from '../services/alarmSoundService';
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

  // Check today's tasks and evaluate alarm triggers
  useEffect(() => {
    if (!user) return;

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
                new Notification(`LifeGrid Alarm: ${task.title}`, {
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

  if (!user) return null;

  return (
    <>
      {/* Active Alarm Modal / Banner */}
      {activeAlarmTask && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-slate-950/85 backdrop-blur-md animate-in fade-in duration-200">
          <div className="bg-slate-900 border-2 border-amber-500/80 rounded-3xl p-6 sm:p-8 max-w-md w-full shadow-2xl text-center space-y-6 relative overflow-hidden">
            {/* Ambient pulse glow */}
            <div className="absolute inset-0 bg-amber-500/10 animate-pulse pointer-events-none" />

            {/* Ringing Bell Icon */}
            <div className="w-20 h-20 rounded-full bg-amber-500/20 border-2 border-amber-500 flex items-center justify-center mx-auto text-amber-400 shadow-xl shadow-amber-500/20 animate-bounce">
              <Bell className="w-10 h-10 animate-wiggle" />
            </div>

            <div>
              <span className="text-xs font-bold uppercase tracking-wider text-amber-400 bg-amber-500/15 border border-amber-500/30 px-3 py-1 rounded-full">
                Scheduled Routine Alarm
              </span>
              <h2 className="text-2xl font-black text-white mt-3 leading-snug">
                {activeAlarmTask.title}
              </h2>
              <div className="flex items-center justify-center space-x-2 text-sm font-mono text-sky-400 mt-2">
                <Clock className="w-4 h-4" />
                <span>Scheduled: {activeAlarmTask.scheduledStartTime?.substring(0, 5)} - {activeAlarmTask.scheduledEndTime?.substring(0, 5)}</span>
              </div>
              {activeAlarmTask.category && (
                <p className="text-xs text-slate-400 mt-1 font-semibold uppercase tracking-wider">
                  {activeAlarmTask.category} Routine
                </p>
              )}
            </div>

            {/* Action Buttons: Stop & Snooze */}
            <div className="grid grid-cols-2 gap-3 pt-2">
              <button
                onClick={handleSnoozeAlarm}
                className="w-full py-3 px-4 bg-slate-800 hover:bg-slate-750 text-slate-200 text-xs font-bold rounded-2xl border border-slate-700 transition-all flex items-center justify-center space-x-2"
              >
                <Clock className="w-4 h-4 text-sky-400" />
                <span>Snooze (5 Min)</span>
              </button>

              <button
                onClick={handleStopAlarm}
                className="w-full py-3 px-4 bg-gradient-to-r from-amber-500 to-rose-500 hover:from-amber-400 hover:to-rose-400 text-slate-950 text-xs font-black rounded-2xl shadow-lg shadow-amber-500/25 transition-all flex items-center justify-center space-x-2"
              >
                <VolumeX className="w-4 h-4" />
                <span>Stop Alarm</span>
              </button>
            </div>

            {/* Future Face Recognition hook preview indicator */}
            <div className="pt-2 border-t border-slate-800 flex items-center justify-center space-x-1.5 text-[11px] text-slate-500">
              <ScanFace className="w-3.5 h-3.5 text-indigo-400" />
              <span>Face Recognition Dismissal: Architecture Ready (Phase 7)</span>
            </div>
          </div>
        </div>
      )}

      {/* Floating Permission Pill if notifications are not yet allowed */}
      {notificationPermission === 'default' && (
        <div className="fixed bottom-4 right-4 z-40 bg-slate-900 border border-amber-500/40 rounded-2xl p-3 shadow-2xl flex items-center space-x-3 text-xs max-w-sm backdrop-blur-md">
          <div className="w-8 h-8 rounded-xl bg-amber-500/20 text-amber-400 flex items-center justify-center flex-shrink-0">
            <Volume2 className="w-4 h-4" />
          </div>
          <div className="flex-1">
            <p className="font-bold text-white">Enable Browser Alarms</p>
            <p className="text-[11px] text-slate-400">Allow audio and popups for scheduled tasks.</p>
          </div>
          <button
            onClick={requestPermission}
            className="px-3 py-1.5 bg-amber-500 hover:bg-amber-400 text-slate-950 font-bold rounded-xl transition-colors flex-shrink-0"
          >
            Allow
          </button>
        </div>
      )}
    </>
  );
}
