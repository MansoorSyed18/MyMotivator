import React, { useState, useEffect, useCallback } from 'react';
import {
  Settings as SettingsIcon,
  Server,
  Bell,
  Clock,
  ShieldCheck,
  ShieldAlert,
  Volume2,
  VolumeX,
  RefreshCw,
  CheckCircle2,
  AlertTriangle,
  Smartphone,
  BatteryCharging,
  ExternalLink,
  Info,
  Trash2,
  Play,
} from 'lucide-react';
import api, {
  getApiBaseUrl,
  setApiBaseUrl,
  clearApiBaseUrl,
  testBackendConnection,
  isNativeAndroid,
} from '../services/api';
import {
  isNativeAlarmAvailable,
  getAlarmPermissionStatus,
  requestNotificationPermission,
  openExactAlarmSettings,
  openFullScreenIntentSettings,
  openBatteryOptimizationSettings,
  syncActivitiesToNativeAlarms,
  getScheduledNativeAlarms,
  getClockSyncStatusMap,
  previewAlarmSound,
  stopAlarmPreview,
  triggerTestAlarm,
} from '../services/nativeAlarmService';
import { AVAILABLE_ALARM_SOUNDS } from '../services/alarmSoundService';
import { useAuth } from '../context/AuthContext';

export default function Settings() {
  const { isAuthenticated } = useAuth();
  const nativeAndroid = isNativeAlarmAvailable();

  const [serverUrl, setServerUrl] = useState(() => getApiBaseUrl() || '');
  const [testingConn, setTestingConn] = useState(false);
  const [connStatus, setConnStatus] = useState(null);

  const [permissions, setPermissions] = useState(null);
  const [scheduledAlarms, setScheduledAlarms] = useState([]);
  const [clockSyncMap, setClockSyncMap] = useState({});
  const [syncing, setSyncing] = useState(false);
  const [alarmToast, setAlarmToast] = useState(null);

  const [testSound, setTestSound] = useState('gentle_chime');
  const [testSnooze, setTestSnooze] = useState(5);
  const [testVibration, setTestVibration] = useState(true);
  const [testDelay, setTestDelay] = useState(5);
  const [previewing, setPreviewing] = useState(false);

  const showToast = (type, text) => {
    setAlarmToast({ type, text });
    setTimeout(() => setAlarmToast(null), 5000);
  };

  const refreshNativeState = useCallback(async () => {
    try {
      const [perms, alarmsRes, clockMap] = await Promise.all([
        getAlarmPermissionStatus(),
        getScheduledNativeAlarms(),
        getClockSyncStatusMap(),
      ]);
      setPermissions(perms);
      setScheduledAlarms(alarmsRes?.alarms || []);
      setClockSyncMap(clockMap || {});
    } catch (e) {
      console.error('Failed to read alarm state', e);
    }
  }, []);

  useEffect(() => {
    refreshNativeState();
  }, [refreshNativeState]);

  const handleSaveServerUrl = async () => {
    const saved = setApiBaseUrl(serverUrl);
    setServerUrl(saved);
    await handleTestConnection(saved);
  };

  const handleTestConnection = async (urlOverride) => {
    setTestingConn(true);
    setConnStatus(null);
    const result = await testBackendConnection(urlOverride !== undefined ? urlOverride : serverUrl);
    setConnStatus(result);
    setTestingConn(false);
  };

  const handleResetServerUrl = () => {
    clearApiBaseUrl();
    setServerUrl(getApiBaseUrl() || '');
    setConnStatus({ ok: true, message: 'Server URL cleared. Using default configuration.' });
  };

  const handleSyncAllAlarms = async () => {
    if (!isAuthenticated) {
      showToast('ERROR', 'Please sign in first to synchronize activity alarms.');
      return;
    }
    setSyncing(true);
    try {
      const res = await api.get('/activities');
      const syncResult = await syncActivitiesToNativeAlarms(res.data || [], 'Asia/Kolkata');
      await refreshNativeState();
      if (nativeAndroid) {
        const msg = syncResult.exactCount > 0 || syncResult.inexactCount > 0
          ? `Synced ${syncResult.scheduledCount} alarm(s): ${syncResult.exactCount} exact, ${syncResult.inexactCount} inexact.`
          : 'All alarms synchronized (0 active alarms pending).';
        showToast(syncResult.inexactCount > 0 ? 'WARN' : 'SUCCESS', msg);
      } else {
        showToast('INFO', 'Running in web browser mode. Native alarm sync activates in the Android app.');
      }
    } catch (e) {
      showToast('ERROR', e.message || 'Failed to synchronize alarms.');
    } finally {
      setSyncing(false);
    }
  };

  const handleRequestNotifications = async () => {
    const res = await requestNotificationPermission();
    await refreshNativeState();
    showToast(res.granted ? 'SUCCESS' : 'WARN', res.granted ? 'Notification permission granted.' : 'Notification permission denied.');
  };

  const handlePreviewToggle = async () => {
    if (previewing) {
      await stopAlarmPreview();
      setPreviewing(false);
    } else {
      setPreviewing(true);
      await previewAlarmSound(testSound);
      setTimeout(() => setPreviewing(false), 3000);
    }
  };

  const handleRunTestAlarm = async () => {
    try {
      const res = await triggerTestAlarm({
        title: 'MyMotivator Test Alarm',
        sound: testSound,
        snoozeMinutes: testSnooze,
        vibrationEnabled: testVibration,
        delaySeconds: testDelay,
      });
      if (nativeAndroid) {
        if (res.status === 'SCHEDULED_EXACT') {
          showToast('SUCCESS', `Test alarm scheduled to ring in ${testDelay}s.`);
        } else if (res.status === 'SCHEDULED_INEXACT') {
          showToast('WARN', 'Test alarm scheduled using inexact fallback.');
        } else {
          showToast('ERROR', res.message || `Status: ${res.status}`);
        }
      } else {
        showToast('INFO', 'Played browser audio preview.');
      }
      refreshNativeState();
    } catch (e) {
      showToast('ERROR', e.message || 'Failed to trigger test alarm.');
    }
  };

  return (
    <div className="lg-page">
      <div className="lg-card p-5">
        <div className="flex items-center gap-1.5 text-xs font-semibold uppercase tracking-wider text-accent">
          <SettingsIcon className="w-3.5 h-3.5" />
          <span>{nativeAndroid ? 'Android Native Mode' : 'Web Browser Mode'}</span>
        </div>
        <h1 className="text-2xl font-bold text-ink tracking-tight mt-0.5">Settings</h1>
        <p className="text-xs text-ink-muted mt-0.5">
          Manage backend server connectivity, notification permissions, and alarm preferences.
        </p>
      </div>

      {alarmToast && (
        <div
          className={`p-3.5 rounded-xl border text-xs font-medium flex items-center gap-2.5 ${
            alarmToast.type === 'SUCCESS'
              ? 'bg-success-soft border-success-border text-success'
              : alarmToast.type === 'WARN'
                ? 'bg-warning-soft border-warning-border text-warning'
                : alarmToast.type === 'INFO'
                  ? 'bg-accent-soft border-accent-border text-accent'
                  : 'bg-danger-soft border-danger-border text-danger'
          }`}
        >
          {alarmToast.type === 'SUCCESS' ? (
            <CheckCircle2 className="w-4 h-4 flex-shrink-0" />
          ) : (
            <AlertTriangle className="w-4 h-4 flex-shrink-0" />
          )}
          <span>{alarmToast.text}</span>
        </div>
      )}

      {/* Backend Server URL */}
      <div className="lg-card p-5 space-y-4">
        <div className="flex items-center gap-2.5 pb-3 border-b border-borderSoft">
          <Server className="w-5 h-5 text-accent" />
          <div>
            <h2 className="text-sm font-bold text-ink">Backend Server URL</h2>
            <p className="text-xs text-ink-muted">
              {isNativeAndroid()
                ? 'Enter your local Wi-Fi server URL or HTTPS production API URL.'
                : 'Defaults to /api proxy on web. Override only when targeting another server.'}
            </p>
          </div>
        </div>

        <input
          type="url"
          value={serverUrl}
          onChange={(e) => setServerUrl(e.target.value)}
          placeholder="https://your-mymotivator-api.example.com/api"
          className="lg-input font-mono text-xs"
        />

        <div className="flex flex-wrap gap-2">
          <button type="button" onClick={handleSaveServerUrl} disabled={testingConn} className="lg-btn-primary">
            {testingConn ? 'Testing...' : 'Save & Test'}
          </button>
          <button type="button" onClick={() => handleTestConnection()} disabled={testingConn} className="lg-btn-secondary">
            Test Connection
          </button>
          <button
            type="button"
            onClick={handleResetServerUrl}
            className="inline-flex items-center gap-1 px-3 py-2 text-xs font-medium text-ink-muted hover:text-danger"
          >
            <Trash2 className="w-3.5 h-3.5" />
            <span>Clear</span>
          </button>
        </div>

        {connStatus && (
          <div
            className={`p-3 rounded-xl text-xs border ${
              connStatus.ok
                ? 'bg-success-soft border-success-border text-success'
                : 'bg-danger-soft border-danger-border text-danger'
            }`}
          >
            {connStatus.message}
          </div>
        )}
      </div>

      {/* Permissions & Health */}
      <div className="lg-card p-5 space-y-4">
        <div className="flex items-center justify-between pb-3 border-b border-borderSoft">
          <div className="flex items-center gap-2.5">
            <ShieldCheck className="w-5 h-5 text-success" />
            <div>
              <h2 className="text-sm font-bold text-ink">Alarm Permissions</h2>
              <p className="text-xs text-ink-muted">Browser or device permissions required for timely alerts.</p>
            </div>
          </div>
          <button type="button" onClick={refreshNativeState} className="p-2 text-ink-muted hover:text-accent rounded-lg hover:bg-subtle">
            <RefreshCw className="w-4 h-4" />
          </button>
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 text-xs">
          <div className="p-3.5 rounded-xl bg-subtle/60 border border-borderSoft flex items-center justify-between gap-2">
            <div className="flex items-center gap-2.5">
              {permissions?.notificationsGranted ? <ShieldCheck className="w-4 h-4 text-success" /> : <ShieldAlert className="w-4 h-4 text-warning" />}
              <div>
                <p className="font-semibold text-ink">Notifications</p>
                <p className="text-[11px] text-ink-muted">{permissions?.notificationsGranted ? 'Allowed' : 'Permission needed'}</p>
              </div>
            </div>
            {!permissions?.notificationsGranted && (
              <button onClick={handleRequestNotifications} className="lg-btn-primary py-1 px-2.5 text-[11px]">Allow</button>
            )}
          </div>

          <div className="p-3.5 rounded-xl bg-subtle/60 border border-borderSoft flex items-center justify-between gap-2">
            <div className="flex items-center gap-2.5">
              {permissions?.exactAlarmsAllowed ? <ShieldCheck className="w-4 h-4 text-success" /> : <Clock className="w-4 h-4 text-ink-faint" />}
              <div>
                <p className="font-semibold text-ink">Exact Alarms</p>
                <p className="text-[11px] text-ink-muted">{!nativeAndroid ? 'Android app only' : permissions?.exactAlarmsAllowed ? 'Enabled' : 'Inexact fallback'}</p>
              </div>
            </div>
            {nativeAndroid && !permissions?.exactAlarmsAllowed && (
              <button onClick={openExactAlarmSettings} className="lg-btn-secondary py-1 px-2.5 text-[11px]">
                Open <ExternalLink className="w-3 h-3" />
              </button>
            )}
          </div>

          <div className="p-3.5 rounded-xl bg-subtle/60 border border-borderSoft flex items-center justify-between gap-2">
            <div className="flex items-center gap-2.5">
              <Smartphone className={`w-4 h-4 ${permissions?.fullScreenIntentAllowed ? 'text-success' : 'text-ink-faint'}`} />
              <div>
                <p className="font-semibold text-ink">Full-Screen Alert</p>
                <p className="text-[11px] text-ink-muted">{!nativeAndroid ? 'Android app only' : permissions?.fullScreenIntentAllowed ? 'Enabled' : 'Optional'}</p>
              </div>
            </div>
            {nativeAndroid && !permissions?.fullScreenIntentAllowed && (
              <button onClick={openFullScreenIntentSettings} className="lg-btn-secondary py-1 px-2.5 text-[11px]">
                Open <ExternalLink className="w-3 h-3" />
              </button>
            )}
          </div>

          <div className="p-3.5 rounded-xl bg-subtle/60 border border-borderSoft flex items-center justify-between gap-2">
            <div className="flex items-center gap-2.5">
              <BatteryCharging className={`w-4 h-4 ${permissions?.ignoringBatteryOptimizations ? 'text-success' : 'text-ink-faint'}`} />
              <div>
                <p className="font-semibold text-ink">Battery Optimization</p>
                <p className="text-[11px] text-ink-muted">{!nativeAndroid ? 'Android app only' : permissions?.ignoringBatteryOptimizations ? 'Unrestricted' : 'Standard'}</p>
              </div>
            </div>
            {nativeAndroid && !permissions?.ignoringBatteryOptimizations && (
              <button onClick={openBatteryOptimizationSettings} className="lg-btn-secondary py-1 px-2.5 text-[11px]">
                Open <ExternalLink className="w-3 h-3" />
              </button>
            )}
          </div>
        </div>
      </div>

      {/* Alarm Audio Preview & Test */}
      <div className="lg-card p-5 space-y-4">
        <div className="flex flex-wrap items-center justify-between gap-3 pb-3 border-b border-borderSoft">
          <div className="flex items-center gap-2.5">
            <Bell className="w-5 h-5 text-warning" />
            <div>
              <h2 className="text-sm font-bold text-ink">Alarm Tone Preview</h2>
              <p className="text-xs text-ink-muted">Preview built-in tones or test alert behavior.</p>
            </div>
          </div>
          <button type="button" onClick={handleSyncAllAlarms} disabled={syncing} className="lg-btn-secondary">
            <RefreshCw className={`w-3.5 h-3.5 text-accent ${syncing ? 'animate-spin' : ''}`} />
            <span>{syncing ? 'Syncing...' : 'Sync Alarms'}</span>
          </button>
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-3 gap-3 text-xs">
          <div>
            <label className="lg-label">Alarm Tone</label>
            <select value={testSound} onChange={(e) => setTestSound(e.target.value)} className="lg-input py-2 text-xs">
              {AVAILABLE_ALARM_SOUNDS.map((s) => (
                <option key={s.id} value={s.id}>{s.label}</option>
              ))}
            </select>
          </div>
          <div>
            <label className="lg-label">Snooze Duration</label>
            <select value={testSnooze} onChange={(e) => setTestSnooze(Number(e.target.value))} className="lg-input py-2 text-xs">
              {[5, 10, 15, 20, 30].map((m) => (
                <option key={m} value={m}>{m} minutes</option>
              ))}
            </select>
          </div>
          <div>
            <label className="lg-label">Test Delay</label>
            <select value={testDelay} onChange={(e) => setTestDelay(Number(e.target.value))} className="lg-input py-2 text-xs">
              <option value={5}>5 seconds</option>
              <option value={15}>15 seconds</option>
              <option value={30}>30 seconds</option>
              <option value={60}>60 seconds</option>
            </select>
          </div>
        </div>

        <div className="flex flex-wrap items-center justify-between gap-3">
          <label className="inline-flex items-center gap-2 text-xs text-ink-secondary cursor-pointer">
            <input
              type="checkbox"
              checked={testVibration}
              onChange={(e) => setTestVibration(e.target.checked)}
              className="rounded border-borderSoft text-accent"
            />
            <span>Vibrate when ringing (mobile)</span>
          </label>
          <div className="flex gap-2">
            <button type="button" onClick={handlePreviewToggle} className="lg-btn-secondary">
              {previewing ? <VolumeX className="w-4 h-4 text-danger" /> : <Volume2 className="w-4 h-4 text-accent" />}
              <span>{previewing ? 'Stop' : 'Preview Tone'}</span>
            </button>
            <button type="button" onClick={handleRunTestAlarm} className="lg-btn-primary">
              <Play className="w-3.5 h-3.5" />
              <span>Test Alarm</span>
            </button>
          </div>
        </div>
      </div>

      {/* Scheduled Alarms Info */}
      <div className="lg-card p-5 space-y-3">
        <h2 className="text-sm font-bold text-ink inline-flex items-center gap-2">
          <Clock className="w-4 h-4 text-accent" />
          Active Device Alarms ({scheduledAlarms.length})
        </h2>
        {scheduledAlarms.length === 0 ? (
          <div className="p-4 text-center text-xs text-ink-muted bg-subtle/60 rounded-xl border border-dashed border-borderSoft">
            No device-level alarms registered yet.
          </div>
        ) : (
          <div className="space-y-2">
            {scheduledAlarms.map((alarm) => (
              <div key={alarm.activityId} className="p-3 rounded-xl bg-subtle/60 border border-borderSoft flex flex-col sm:flex-row sm:items-center justify-between gap-2 text-xs">
                <div>
                  <p className="font-semibold text-ink">{alarm.title}</p>
                  <p className="text-[11px] text-ink-muted font-mono">
                    {String(alarm.startTime || '').substring(0, 5)} • Lead {alarm.alarmMinutesBefore || 0}m • Tone {alarm.alarmSound}
                  </p>
                </div>
                <div className="flex gap-1.5">
                  <span className="text-[10px] font-bold px-2 py-0.5 rounded-full bg-accent-soft text-accent border border-accent-border">
                    {alarm.scheduleStatus}
                  </span>
                  {clockSyncMap[String(alarm.activityId)] && (
                    <span className="text-[10px] font-bold px-2 py-0.5 rounded-full bg-lavender-soft text-lavender border border-lavender-border">
                      Clock: {clockSyncMap[String(alarm.activityId)].status}
                    </span>
                  )}
                </div>
              </div>
            ))}
          </div>
        )}
        <div className="flex items-start gap-2 p-3 rounded-xl bg-subtle/60 border border-borderSoft text-[11px] text-ink-muted">
          <Info className="w-4 h-4 text-accent flex-shrink-0 mt-0.5" />
          <span>Browser-based alarms work while the tab is open. Background lock-screen alarms require the mobile app.</span>
        </div>
      </div>
    </div>
  );
}
