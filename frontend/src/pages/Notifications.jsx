import React, { useState, useEffect } from 'react';
import api from '../services/api';
import {
  Bell,
  Mail,
  Clock,
  RefreshCw,
  Filter,
  CheckCircle2,
  XCircle,
  Send,
  AlertCircle,
  Save,
  ShieldCheck,
} from 'lucide-react';

/**
 * Privacy-friendly Notification Center.
 * Displays ONLY notification type, related activity title, date/time, and delivery status (Sent / Failed / Pending).
 * Never displays recipient email addresses, email bodies, HTML contents, or SMTP technical details.
 */
export default function Notifications() {
  const [logs, setLogs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [eventFilter, setEventFilter] = useState('ALL');

  // Account notification preference (writes to backend safely, no raw address echo in history)
  const [commonEmail, setCommonEmail] = useState('');
  const [savingSettings, setSavingSettings] = useState(false);
  const [settingsFeedback, setSettingsFeedback] = useState(null);

  // Simple connectivity test trigger
  const [testing, setTesting] = useState(false);
  const [testNotice, setTestNotice] = useState(null);

  const fetchLogs = async () => {
    try {
      setLoading(true);
      const res = await api.get('/notifications');
      setLogs(res.data || []);
    } catch (err) {
      console.error('Failed to load notification history', err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchLogs();
  }, []);

  const handleSavePreference = async (e) => {
    e.preventDefault();
    setSettingsFeedback(null);
    const trimmed = commonEmail.trim();
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (trimmed && !emailRegex.test(trimmed)) {
      setSettingsFeedback({ type: 'error', text: 'Please enter a valid email address.' });
      return;
    }

    try {
      setSavingSettings(true);
      await api.put('/notifications/settings', { commonEmail: trimmed || null });
      setCommonEmail('');
      setSettingsFeedback({ type: 'success', text: 'Notification preference updated.' });
      setTimeout(() => setSettingsFeedback(null), 4000);
    } catch (err) {
      setSettingsFeedback({
        type: 'error',
        text: err.response?.data?.message || 'Could not update preference.',
      });
    } finally {
      setSavingSettings(false);
    }
  };

  const handleSendTest = async () => {
    try {
      setTesting(true);
      setTestNotice(null);
      const res = await api.post('/notifications/test', { emailRecipientType: 'COMMON' });
      const rawStatus = res.data?.email?.status;
      const sent = rawStatus === 'SENT_TO_PROVIDER' || rawStatus === 'DELIVERED';
      setTestNotice({
        type: sent ? 'success' : 'error',
        text: sent ? 'Email notification sent successfully.' : 'Email notification could not be sent.',
      });
      fetchLogs();
    } catch {
      setTestNotice({ type: 'error', text: 'Email notification could not be sent.' });
    } finally {
      setTesting(false);
    }
  };

  const normalizeStatus = (raw) => {
    if (raw === 'SENT_TO_PROVIDER' || raw === 'DELIVERED' || raw === 'SENT') {
      return {
        label: 'Sent',
        cls: 'bg-success-soft text-success border-success-border',
        icon: CheckCircle2,
      };
    }
    if (raw === 'PENDING' || raw === 'NOT_CONFIGURED' || raw === 'QUEUED') {
      return {
        label: 'Pending',
        cls: 'bg-warning-soft text-warning border-warning-border',
        icon: Clock,
      };
    }
    return {
      label: 'Failed',
      cls: 'bg-danger-soft text-danger border-danger-border',
      icon: XCircle,
    };
  };

  const formatEventLabel = (eventType) => {
    switch (eventType) {
      case 'TASK_MISSED':
        return 'Missed Activity';
      case 'UPCOMING_REMINDER':
        return 'Upcoming Reminder';
      case 'TASK_COMPLETED':
        return 'Activity Completed';
      case 'LATE_COMPLETED':
        return 'Late Completion';
      case 'TEST':
        return 'Test Alert';
      default:
        return 'Activity Alert';
    }
  };

  const filteredLogs = logs.filter((log) => {
    if (eventFilter === 'ALL') return true;
    return log.eventType === eventFilter;
  });

  return (
    <div className="lg-page">
      {/* Header */}
      <div className="lg-card p-5 flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div>
          <div className="flex items-center gap-1.5 text-xs font-semibold uppercase tracking-wider text-accent">
            <Bell className="w-3.5 h-3.5" />
            <span>Privacy-First Activity Log</span>
          </div>
          <h1 className="text-2xl font-bold text-ink tracking-tight mt-0.5">
            Notifications
          </h1>
          <p className="text-xs text-ink-muted mt-0.5">
            Clean delivery summary showing notification type, activity, timestamp, and status only.
          </p>
        </div>

        <div className="flex items-center gap-2 self-start sm:self-auto">
          <button
            type="button"
            onClick={handleSendTest}
            disabled={testing}
            className="lg-btn-primary"
          >
            <Send className="w-3.5 h-3.5" />
            <span>{testing ? 'Sending...' : 'Send Test'}</span>
          </button>
          <button
            type="button"
            onClick={fetchLogs}
            className="lg-btn-secondary"
            title="Refresh notification history"
          >
            <RefreshCw className={`w-3.5 h-3.5 text-accent ${loading ? 'animate-spin' : ''}`} />
            <span>Refresh</span>
          </button>
        </div>
      </div>

      {/* Compact Delivery Result Banner (Zero recipient/body/SMTP exposure) */}
      {testNotice && (
        <div
          className={`p-3.5 rounded-xl border text-xs font-medium flex items-center gap-2.5 ${
            testNotice.type === 'success'
              ? 'bg-success-soft border-success-border text-success'
              : 'bg-danger-soft border-danger-border text-danger'
          }`}
        >
          {testNotice.type === 'success' ? (
            <CheckCircle2 className="w-4 h-4 flex-shrink-0" />
          ) : (
            <AlertCircle className="w-4 h-4 flex-shrink-0" />
          )}
          <span>{testNotice.text}</span>
        </div>
      )}

      {/* Privacy-Friendly Delivery Destination Update Card */}
      <div className="lg-card p-5 space-y-3">
        <div className="flex items-center gap-2">
          <ShieldCheck className="w-4 h-4 text-accent" />
          <h2 className="text-sm font-bold text-ink">Update Notification Preference</h2>
        </div>
        <p className="text-xs text-ink-muted">
          Optionally set a default email address for schedules using common routing. For privacy, addresses are never displayed in notification history.
        </p>

        <form onSubmit={handleSavePreference} className="flex flex-col sm:flex-row gap-2.5">
          <input
            type="email"
            value={commonEmail}
            onChange={(e) => setCommonEmail(e.target.value)}
            placeholder="Enter new default notification email (leave blank to reset)"
            className="lg-input flex-1"
          />
          <button type="submit" disabled={savingSettings} className="lg-btn-secondary whitespace-nowrap">
            <Save className="w-3.5 h-3.5 text-accent" />
            <span>{savingSettings ? 'Saving...' : 'Save Preference'}</span>
          </button>
        </form>

        {settingsFeedback && (
          <p
            className={`text-xs font-medium ${
              settingsFeedback.type === 'success' ? 'text-success' : 'text-danger'
            }`}
          >
            {settingsFeedback.text}
          </p>
        )}
      </div>

      {/* Filter Pills */}
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div className="flex items-center gap-1.5 text-xs font-semibold text-ink-muted">
          <Filter className="w-3.5 h-3.5" />
          <span>Filter:</span>
        </div>
        <div className="flex flex-wrap gap-1.5">
          {[
            { id: 'ALL', label: 'All' },
            { id: 'TASK_MISSED', label: 'Missed' },
            { id: 'UPCOMING_REMINDER', label: 'Reminders' },
            { id: 'TASK_COMPLETED', label: 'Completed' },
            { id: 'LATE_COMPLETED', label: 'Late' },
            { id: 'TEST', label: 'Tests' },
          ].map((tab) => (
            <button
              key={tab.id}
              type="button"
              onClick={() => setEventFilter(tab.id)}
              className={`text-xs px-3 py-1.5 rounded-lg font-medium border transition-colors ${
                eventFilter === tab.id
                  ? 'bg-accent-soft text-accent border-accent-border'
                  : 'bg-surface text-ink-secondary border-borderSoft hover:bg-subtle'
              }`}
            >
              {tab.label}
            </button>
          ))}
        </div>
      </div>

      {/* Simplified Privacy-Friendly Notification Entries */}
      {loading ? (
        <div className="lg-card p-12 text-center text-ink-muted text-xs">
          Loading notification history...
        </div>
      ) : filteredLogs.length === 0 ? (
        <div className="lg-card p-12 text-center border-dashed space-y-2">
          <Mail className="w-10 h-10 text-ink-faint mx-auto" />
          <h3 className="text-sm font-bold text-ink">No notifications yet</h3>
          <p className="text-xs text-ink-muted">
            Delivery summaries for reminders and missed activities will appear here.
          </p>
        </div>
      ) : (
        <div className="lg-card divide-y divide-borderSoft overflow-hidden">
          {filteredLogs.map((log) => {
            const st = normalizeStatus(log.deliveryStatus || log.status);
            const StatusIcon = st.icon;
            const activityTitle = log.taskName || log.title || 'Scheduled Activity';
            const sentDate = log.sentAt ? new Date(log.sentAt) : null;

            return (
              <div
                key={log.id}
                className="p-4 flex flex-col sm:flex-row sm:items-center justify-between gap-3 hover:bg-subtle/50 transition-colors"
              >
                <div className="flex items-start gap-3 min-w-0">
                  <div className="w-9 h-9 rounded-xl bg-accent-soft border border-accent-border flex items-center justify-center text-accent flex-shrink-0">
                    <Mail className="w-4 h-4" />
                  </div>
                  <div className="min-w-0 space-y-0.5">
                    <p className="text-sm font-semibold text-ink truncate">
                      {activityTitle}
                    </p>
                    <p className="text-xs text-ink-muted">
                      Notification: <span className="text-ink-secondary font-medium">Email</span>
                      <span className="mx-1.5 text-ink-faint">•</span>
                      <span>{formatEventLabel(log.eventType)}</span>
                    </p>
                  </div>
                </div>

                <div className="flex sm:flex-col items-center sm:items-end justify-between gap-1.5 flex-shrink-0">
                  <span
                    className={`inline-flex items-center gap-1 text-[11px] font-bold px-2.5 py-0.5 rounded-full border ${st.cls}`}
                  >
                    <StatusIcon className="w-3 h-3" />
                    {st.label}
                  </span>
                  {sentDate && (
                    <span className="text-[11px] text-ink-muted font-mono inline-flex items-center gap-1">
                      <Clock className="w-3 h-3" />
                      {sentDate.toLocaleDateString('en-US', { month: 'short', day: 'numeric', timeZone: 'Asia/Kolkata' })},{' '}
                      {sentDate.toLocaleTimeString('en-US', { hour: '2-digit', minute: '2-digit', hour12: true, timeZone: 'Asia/Kolkata' })}
                    </span>
                  )}
                </div>
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
}
