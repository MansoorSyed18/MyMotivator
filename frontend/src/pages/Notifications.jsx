import React, { useState, useEffect } from 'react';
import api from '../services/api';
import { useAuth } from '../context/AuthContext';
import { 
  Bell, 
  Mail, 
  Clock, 
  Send, 
  CheckCircle2, 
  AlertCircle, 
  Sparkles, 
  Key, 
  Filter, 
  AlertTriangle,
  Save,
  Check,
  ShieldCheck,
  RefreshCw,
  Eye,
  EyeOff,
  ChevronDown,
  ChevronUp
} from 'lucide-react';

const Notifications = () => {
  const { user } = useAuth();
  const [logs, setLogs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [testing, setTesting] = useState(false);
  const [testResult, setTestResult] = useState(null);
  const [showEmailDetails, setShowEmailDetails] = useState(false);
  const [customMessage, setCustomMessage] = useState('Missed activity test alert from LifeGrid.');
  const [showConfigHelper, setShowConfigHelper] = useState(false);
  const [eventFilter, setEventFilter] = useState('ALL');

  // Account-level Common Notification Email State
  const [commonEmail, setCommonEmail] = useState('');
  const [accountEmail, setAccountEmail] = useState('');
  const [savingSettings, setSavingSettings] = useState(false);
  const [settingsSuccessMsg, setSettingsSuccessMsg] = useState('');
  const [settingsErrorMsg, setSettingsErrorMsg] = useState('');

  // Developer Test Dispatcher State
  const [testEmailMode, setTestEmailMode] = useState('COMMON'); // COMMON, CUSTOM
  const [customTestEmail, setCustomTestEmail] = useState('');
  const [testError, setTestError] = useState('');

  const fetchSettings = async () => {
    try {
      const res = await api.get('/notifications/settings');
      if (res.data) {
        setCommonEmail(res.data.commonEmail || '');
        setAccountEmail(res.data.accountEmail || user?.email || '');
      }
    } catch (err) {
      console.error('Failed to load notification settings', err);
    }
  };

  const fetchLogs = async () => {
    try {
      setLoading(true);
      const res = await api.get('/notifications');
      setLogs(res.data);
    } catch (err) {
      console.error('Failed to load notification logs', err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchSettings();
    fetchLogs();
  }, []);

  const handleSaveSettings = async (e) => {
    e.preventDefault();
    setSavingSettings(true);
    setSettingsSuccessMsg('');
    setSettingsErrorMsg('');

    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (commonEmail.trim() && !emailRegex.test(commonEmail.trim())) {
      setSettingsErrorMsg('Please provide a valid email address (e.g. yourname@domain.com)');
      setSavingSettings(false);
      return;
    }

    try {
      const payload = {
        commonEmail: commonEmail.trim() || null
      };
      const res = await api.put('/notifications/settings', payload);
      setCommonEmail(res.data.commonEmail || '');
      setAccountEmail(res.data.accountEmail || user?.email || '');
      setSettingsSuccessMsg('Common email settings saved successfully! Schedules set to COMMON will now route here.');
      setTimeout(() => setSettingsSuccessMsg(''), 5000);
    } catch (err) {
      const errorMsg = err.response?.data?.message || err.message || 'Failed to save common email settings.';
      setSettingsErrorMsg(errorMsg);
    } finally {
      setSavingSettings(false);
    }
  };

  const handleSendTestNotification = async () => {
    setTestError('');
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

    if (testEmailMode === 'CUSTOM') {
      if (!customTestEmail.trim()) {
        setTestError('Please provide a custom recipient email address.');
        return;
      }
      if (!emailRegex.test(customTestEmail.trim())) {
        setTestError('Please provide a valid recipient email address (e.g. user@domain.com).');
        return;
      }
    }

    try {
      setTesting(true);
      setTestResult(null);
      setShowEmailDetails(false);

      const payload = {
        emailRecipientType: testEmailMode,
        customEmail: testEmailMode === 'CUSTOM' ? customTestEmail.trim() : undefined,
        message: customMessage.trim() || undefined
      };

      const res = await api.post('/notifications/test', payload);
      setTestResult(res.data);
      fetchLogs();
    } catch (err) {
      console.error('Test notification failed', err);
      const errMsg = err.response?.data?.message || err.message || 'Failed to dispatch test notification.';
      setTestError(errMsg);
    } finally {
      setTesting(false);
    }
  };

  const getStatusBadge = (status) => {
    if (status === 'SENT_TO_PROVIDER') {
      return (
        <span className="text-[10px] font-bold px-2 py-0.5 rounded-md bg-emerald-500/15 text-emerald-300 border border-emerald-500/30">
          SENT TO PROVIDER
        </span>
      );
    }
    if (status === 'DELIVERED') {
      return (
        <span className="text-[10px] font-bold px-2 py-0.5 rounded-md bg-green-500/20 text-green-300 border border-green-500/40">
          DELIVERED
        </span>
      );
    }
    if (status === 'NOT_CONFIGURED') {
      return (
        <span className="text-[10px] font-bold px-2 py-0.5 rounded-md bg-amber-500/15 text-amber-300 border border-amber-500/30">
          NOT CONFIGURED
        </span>
      );
    }
    return (
      <span className="text-[10px] font-bold px-2 py-0.5 rounded-md bg-rose-500/15 text-rose-300 border border-rose-500/30">
        FAILED
      </span>
    );
  };

  const getEventTypeBadge = (eventType) => {
    switch (eventType) {
      case 'TASK_MISSED':
        return (
          <span className="text-[10px] font-bold px-2 py-0.5 rounded-md bg-rose-500/10 text-rose-400 border border-rose-500/30">
            MISSED TASK
          </span>
        );
      case 'UPCOMING_REMINDER':
        return (
          <span className="text-[10px] font-bold px-2 py-0.5 rounded-md bg-sky-500/10 text-sky-400 border border-sky-500/30">
            UPCOMING REMINDER
          </span>
        );
      case 'TASK_COMPLETED':
        return (
          <span className="text-[10px] font-bold px-2 py-0.5 rounded-md bg-emerald-500/10 text-emerald-400 border border-emerald-500/30">
            TASK COMPLETED
          </span>
        );
      case 'LATE_COMPLETED':
        return (
          <span className="text-[10px] font-bold px-2 py-0.5 rounded-md bg-amber-500/10 text-amber-400 border border-amber-500/30">
            LATE COMPLETION
          </span>
        );
      case 'TEST':
      default:
        return (
          <span className="text-[10px] font-bold px-2 py-0.5 rounded-md bg-indigo-500/10 text-indigo-400 border border-indigo-500/30">
            DEV TEST
          </span>
        );
    }
  };

  const maskEmail = (email) => {
    if (!email || email === 'none' || email === 'NOT_SET') return 'N/A';
    if (email.includes('@')) {
      const parts = email.split('@');
      const name = parts[0];
      const domain = parts[1] || '';
      if (name.length <= 2) return `${name.charAt(0)}***@${domain}`;
      return `${name.charAt(0)}***${name.charAt(name.length - 1)}@${domain}`;
    }
    return email;
  };

  const filteredLogs = logs.filter((log) => {
    if (eventFilter === 'ALL') return true;
    return log.eventType === eventFilter;
  });

  const effectiveCommonEmail = commonEmail.trim() || accountEmail || user?.email || 'Not configured';

  return (
    <div className="max-w-5xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {/* Header */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4 bg-slate-800/80 backdrop-blur-md p-5 rounded-2xl border border-slate-700/60 shadow-xl">
        <div>
          <div className="flex items-center space-x-2 text-xs font-semibold uppercase tracking-wider text-sky-400">
            <Mail className="w-3.5 h-3.5" />
            <span>Automated Email Pipeline & Audit</span>
          </div>
          <h1 className="text-2xl sm:text-3xl font-extrabold text-white mt-1">
            Notification Center
          </h1>
          <p className="text-slate-400 text-xs sm:text-sm mt-1">
            Intelligent, task-specific email notifications delivered via Gmail SMTP in Asia/Kolkata timezone.
          </p>
        </div>

        <div className="flex items-center space-x-2">
          <button
            onClick={() => setShowConfigHelper(!showConfigHelper)}
            className="flex items-center space-x-1.5 px-3 py-2 bg-slate-700/80 hover:bg-slate-700 text-slate-300 text-xs font-semibold rounded-xl border border-slate-600/50 transition-all"
          >
            <Key className="w-3.5 h-3.5 text-amber-400" />
            <span>SMTP Config</span>
          </button>
          <button
            onClick={fetchLogs}
            className="flex items-center space-x-1.5 px-3 py-2 bg-slate-700/80 hover:bg-slate-700 text-slate-300 text-xs font-semibold rounded-xl border border-slate-600/50 transition-all"
            title="Refresh logs"
          >
            <RefreshCw className={`w-3.5 h-3.5 text-sky-400 ${loading ? 'animate-spin' : ''}`} />
            <span>Refresh</span>
          </button>
        </div>
      </div>

      {/* SMTP Configuration Helper Card */}
      {showConfigHelper && (
        <div className="bg-slate-900/90 border border-sky-500/30 rounded-2xl p-5 shadow-2xl space-y-3">
          <div className="flex items-center space-x-2 text-sky-400">
            <ShieldCheck className="w-4 h-4" />
            <h3 className="text-sm font-bold">Gmail SMTP Configuration Details</h3>
          </div>
          <div className="text-xs text-slate-300 space-y-2 leading-relaxed">
            <p>
              • <strong className="text-white">Active Channel</strong>: Email notifications are exclusively delivered through official Google Gmail SMTP (<code className="text-sky-300">smtp.gmail.com:587</code>) using TLS encryption.
            </p>
            <p>
              • <strong className="text-white">Scheduler Execution</strong>: Overdue task detection runs automatically every 60 seconds in the background without needing the browser open.
            </p>
            <p>
              • <strong className="text-white">Timezone Reference</strong>: All scheduled task start/end times and notification timestamps are strictly in <code className="text-sky-300">Asia/Kolkata</code>.
            </p>
            <p>
              • <strong className="text-white">Idempotency Guaranteed</strong>: Task occurrences record whether an alert has been dispatched to avoid duplicate emails across scheduler runs.
            </p>
          </div>
        </div>
      )}

      {/* Account-Level Common Email Configuration Card */}
      <div className="bg-slate-900 border border-slate-700/80 rounded-2xl p-5 shadow-xl space-y-4">
        <div className="flex items-center justify-between">
          <div className="flex items-center space-x-3">
            <div className="w-10 h-10 rounded-xl bg-sky-500/10 border border-sky-500/30 flex items-center justify-center text-sky-400">
              <Mail className="w-5 h-5" />
            </div>
            <div>
              <h2 className="text-base font-bold text-white">Account Common Notification Email</h2>
              <p className="text-xs text-slate-400">
                Default recipient for all schedules configured to use COMMON email routing.
              </p>
            </div>
          </div>
        </div>

        {settingsSuccessMsg && (
          <div className="p-3 bg-emerald-500/10 border border-emerald-500/30 rounded-xl text-emerald-300 text-xs flex items-center space-x-2">
            <CheckCircle2 className="w-4 h-4 flex-shrink-0" />
            <span>{settingsSuccessMsg}</span>
          </div>
        )}

        {settingsErrorMsg && (
          <div className="p-3 bg-rose-500/10 border border-rose-500/30 rounded-xl text-rose-300 text-xs flex items-center space-x-2">
            <AlertCircle className="w-4 h-4 flex-shrink-0" />
            <span>{settingsErrorMsg}</span>
          </div>
        )}

        <form onSubmit={handleSaveSettings} className="grid grid-cols-1 md:grid-cols-12 gap-4 items-end">
          <div className="md:col-span-8 space-y-1.5">
            <label className="text-xs font-semibold text-slate-300 flex items-center space-x-1.5">
              <span>Common Email Address</span>
              <span className="text-slate-500 text-[11px]">(Optional — defaults to login email if empty)</span>
            </label>
            <input
              type="email"
              value={commonEmail}
              onChange={(e) => setCommonEmail(e.target.value)}
              placeholder={accountEmail || 'manu21syed@gmail.com'}
              className="w-full px-3 py-2 bg-slate-950 border border-slate-700 rounded-xl text-white text-xs font-mono focus:outline-none focus:border-sky-500"
            />
            <div className="flex items-center space-x-3 text-[11px] text-slate-400 pt-1">
              <span>Account Login Email: <strong className="text-slate-300 font-mono">{accountEmail || user?.email || 'N/A'}</strong></span>
              <span>•</span>
              <span>Current Active Routing: <strong className="text-sky-400 font-mono">{effectiveCommonEmail}</strong></span>
            </div>
          </div>

          <div className="md:col-span-4">
            <button
              type="submit"
              disabled={savingSettings}
              className="w-full flex items-center justify-center space-x-1.5 px-4 py-2 bg-sky-500 hover:bg-sky-400 text-white text-xs font-bold rounded-xl shadow-lg shadow-sky-500/20 transition-all disabled:opacity-50"
            >
              <Save className="w-3.5 h-3.5" />
              <span>{savingSettings ? 'Saving...' : 'Save Common Email'}</span>
            </button>
          </div>
        </form>
      </div>

      {/* Developer Connectivity Test Station */}
      <div className="bg-gradient-to-r from-slate-900 via-sky-950/20 to-slate-900 border border-sky-500/30 rounded-2xl p-5 shadow-xl space-y-4">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
          <div>
            <span className="text-xs font-bold uppercase tracking-wider text-sky-400 flex items-center space-x-1.5">
              <Sparkles className="w-3.5 h-3.5" />
              <span>Gmail SMTP Real Test Dispatcher</span>
            </span>
            <p className="text-xs text-slate-400 mt-0.5">
              Send an immediate test email via Gmail SMTP to verify end-to-end delivery without waiting for a scheduled task.
            </p>
          </div>
        </div>

        {testError && (
          <div className="p-3 bg-rose-500/10 border border-rose-500/30 rounded-xl text-rose-300 text-xs flex items-center space-x-2">
            <AlertCircle className="w-4 h-4 flex-shrink-0" />
            <span>{testError}</span>
          </div>
        )}

        <div className="grid grid-cols-1 md:grid-cols-12 gap-3 pt-2">
          {/* Destination Mode Selector */}
          <div className="md:col-span-6 space-y-1">
            <div className="flex items-center justify-between">
              <label className="text-xs font-semibold text-slate-300">Test Email Destination</label>
              <div className="flex items-center space-x-3 text-[11px]">
                <label className="flex items-center space-x-1 text-slate-400 cursor-pointer">
                  <input
                    type="radio"
                    name="testEmailMode"
                    value="COMMON"
                    checked={testEmailMode === 'COMMON'}
                    onChange={() => setTestEmailMode('COMMON')}
                  />
                  <span>Common ({maskEmail(effectiveCommonEmail)})</span>
                </label>
                <label className="flex items-center space-x-1 text-slate-400 cursor-pointer">
                  <input
                    type="radio"
                    name="testEmailMode"
                    value="CUSTOM"
                    checked={testEmailMode === 'CUSTOM'}
                    onChange={() => setTestEmailMode('CUSTOM')}
                  />
                  <span>Custom</span>
                </label>
              </div>
            </div>

            {testEmailMode === 'CUSTOM' ? (
              <input
                type="email"
                value={customTestEmail}
                onChange={(e) => setCustomTestEmail(e.target.value)}
                className="w-full px-3 py-2 bg-slate-950 border border-slate-700 rounded-xl text-white text-xs font-mono focus:outline-none focus:border-sky-500"
                placeholder="custom-recipient@example.com"
              />
            ) : (
              <input
                type="text"
                disabled
                value={`Routing to: ${effectiveCommonEmail}`}
                className="w-full px-3 py-2 bg-slate-950/60 border border-slate-800 rounded-xl text-slate-400 text-xs font-mono"
              />
            )}
          </div>

          {/* Test message text */}
          <div className="md:col-span-6 space-y-1">
            <label className="text-xs font-semibold text-slate-300">Custom Notification Message</label>
            <input
              type="text"
              value={customMessage}
              onChange={(e) => setCustomMessage(e.target.value)}
              className="w-full px-3 py-2 bg-slate-950 border border-slate-700 rounded-xl text-white text-xs focus:outline-none focus:border-sky-500"
              placeholder="Test alert message"
            />
          </div>

          <div className="md:col-span-12 flex justify-end pt-1">
            <button
              onClick={handleSendTestNotification}
              disabled={testing}
              className="flex items-center justify-center space-x-2 px-5 py-2.5 bg-gradient-to-r from-sky-500 to-indigo-600 hover:from-sky-400 hover:to-indigo-500 text-white text-xs font-bold rounded-xl shadow-lg shadow-sky-500/20 transition-all disabled:opacity-50"
            >
              <Send className="w-3.5 h-3.5" />
              <span>{testing ? 'Dispatching via Gmail SMTP...' : 'Send Real Test Email'}</span>
            </button>
          </div>
        </div>
      </div>

      {/* Simplified Test Notification Toast & Optional Details Preview */}
      {testResult && testResult.email && (() => {
        const isSuccess = testResult.email.status === 'SENT_TO_PROVIDER' || testResult.email.status === 'DELIVERED';
        return (
          <div className="bg-slate-900 border border-slate-700/80 rounded-2xl p-4 sm:p-5 shadow-2xl space-y-3 animate-in fade-in duration-150">
            {/* Small Compact Toast Banner */}
            <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
              <div className="flex items-center space-x-3">
                <div className={`w-9 h-9 rounded-xl flex items-center justify-center flex-shrink-0 ${
                  isSuccess ? 'bg-emerald-500/15 text-emerald-400 border border-emerald-500/30' : 'bg-rose-500/15 text-rose-400 border border-rose-500/30'
                }`}>
                  {isSuccess ? <CheckCircle2 className="w-5 h-5" /> : <AlertCircle className="w-5 h-5" />}
                </div>
                <div>
                  <h4 className="text-sm font-bold text-white">
                    {isSuccess ? "Email notification sent successfully." : "Email notification could not be sent."}
                  </h4>
                  <p className="text-xs text-slate-400 font-mono">
                    To: {maskEmail(testResult.email.recipient)} • {new Date(testResult.timestamp).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit', second: '2-digit' })}
                  </p>
                </div>
              </div>

              {/* Optional View Email Details Action Button */}
              <button
                onClick={() => setShowEmailDetails(!showEmailDetails)}
                className="flex items-center space-x-1.5 px-3 py-1.5 bg-slate-800 hover:bg-slate-750 text-slate-300 hover:text-white rounded-xl text-xs font-semibold border border-slate-700 transition-colors self-start sm:self-auto"
              >
                {showEmailDetails ? (
                  <>
                    <EyeOff className="w-3.5 h-3.5 text-sky-400" />
                    <span>Hide Email Details</span>
                    <ChevronUp className="w-3.5 h-3.5 text-slate-400" />
                  </>
                ) : (
                  <>
                    <Eye className="w-3.5 h-3.5 text-sky-400" />
                    <span>View Email Details</span>
                    <ChevronDown className="w-3.5 h-3.5 text-slate-400" />
                  </>
                )}
              </button>
            </div>

            {/* Collapsed by default: Expanded only on explicit user request */}
            {showEmailDetails && (
              <div className="mt-3 pt-3 border-t border-slate-800/80 p-4 rounded-xl bg-slate-950 border border-slate-800 space-y-2 animate-in fade-in duration-150">
                <div className="flex items-center justify-between">
                  <span className="text-xs font-bold text-slate-300 flex items-center space-x-1.5">
                    <Mail className="w-3.5 h-3.5 text-sky-400" />
                    <span>Gmail SMTP Transmission Details</span>
                  </span>
                  {getStatusBadge(testResult.email.status)}
                </div>
                <div className="text-xs text-slate-400 font-mono">
                  Full Destination: {testResult.email.recipient}
                </div>
                <div className="text-xs text-slate-300 leading-snug whitespace-pre-line bg-slate-900/60 p-3 rounded-lg border border-slate-800/80 font-mono">
                  {testResult.email.details}
                </div>
              </div>
            )}
          </div>
        );
      })()}

      {/* History Filter Tabs */}
      <div className="flex flex-wrap items-center justify-between gap-3 border-b border-slate-800 pb-3">
        <div className="flex items-center space-x-2">
          <Filter className="w-4 h-4 text-slate-500" />
          <span className="text-xs font-semibold text-slate-400 uppercase tracking-wider">Event Filter:</span>
        </div>
        <div className="flex flex-wrap gap-1.5">
          {[
            { id: 'ALL', label: 'All Alerts' },
            { id: 'TASK_MISSED', label: 'Missed Tasks' },
            { id: 'UPCOMING_REMINDER', label: 'Upcoming Reminders' },
            { id: 'TASK_COMPLETED', label: 'Completions' },
            { id: 'LATE_COMPLETED', label: 'Late Completed' },
            { id: 'TEST', label: 'Developer Tests' }
          ].map((tab) => (
            <button
              key={tab.id}
              onClick={() => setEventFilter(tab.id)}
              className={`text-xs px-3 py-1 rounded-lg font-medium transition-colors ${
                eventFilter === tab.id
                  ? 'bg-sky-500/20 text-sky-300 border border-sky-500/30'
                  : 'text-slate-400 hover:text-white'
              }`}
            >
              {tab.label}
            </button>
          ))}
        </div>
      </div>

      {/* Notification Logs List */}
      {loading ? (
        <div className="p-16 text-center text-slate-400">
          <div className="w-8 h-8 border-4 border-sky-500 border-t-transparent rounded-full animate-spin mx-auto mb-3" />
          <p className="text-sm">Fetching alert audit logs...</p>
        </div>
      ) : filteredLogs.length === 0 ? (
        <div className="bg-slate-800/40 border border-dashed border-slate-700 rounded-2xl p-12 text-center">
          <Mail className="w-12 h-12 text-slate-600 mx-auto mb-3" />
          <h3 className="text-base font-semibold text-slate-300">No alert records found</h3>
          <p className="text-slate-500 text-sm mt-1 max-w-sm mx-auto">
            {eventFilter === 'ALL'
              ? 'When scheduled activities trigger reminders or deadlines, email delivery records will be logged here automatically.'
              : `No alerts found for event filter '${eventFilter}'.`}
          </p>
        </div>
      ) : (
        <div className="space-y-3.5">
          {filteredLogs.map((log) => (
            <div
              key={log.id}
              className="bg-slate-800/60 backdrop-blur-md p-4 sm:p-5 rounded-2xl border border-slate-700/60 flex flex-col md:flex-row md:items-start justify-between gap-4 shadow-lg hover:border-slate-600 transition-all"
            >
              <div className="flex items-start space-x-3.5 flex-1">
                <div className="w-10 h-10 rounded-xl bg-slate-900 border border-slate-700 flex items-center justify-center flex-shrink-0 mt-0.5">
                  <Mail className="w-4 h-4 text-sky-400" />
                </div>
                <div className="space-y-1.5 flex-1">
                  <div className="flex flex-wrap items-center gap-2">
                    {getEventTypeBadge(log.eventType)}
                    <span className="text-xs font-bold text-sky-400">EMAIL</span>
                    <span className="text-slate-600 text-xs">•</span>
                    <span className="text-xs text-slate-400 font-mono">
                      To: {maskEmail(log.recipient)}
                    </span>
                    {log.recipientType && (
                      <span className="text-[9px] uppercase font-bold px-1.5 py-0.5 rounded bg-slate-900 border border-slate-700 text-slate-400">
                        {log.recipientType}
                      </span>
                    )}
                  </div>

                  <div className="flex items-center space-x-2">
                    <h4 className="text-sm font-bold text-white">{log.title}</h4>
                    {log.taskName && (
                      <span className="text-[11px] text-sky-400 font-medium">({log.taskName})</span>
                    )}
                  </div>

                  <p className="text-xs text-slate-300 whitespace-pre-line leading-relaxed bg-slate-950/70 p-3 rounded-xl border border-slate-800">
                    {log.message}
                  </p>

                  {log.failureReason && (
                    <div className="text-[11px] text-rose-400 flex items-center space-x-1.5 mt-1">
                      <AlertTriangle className="w-3.5 h-3.5 flex-shrink-0" />
                      <span>Reason: {log.failureReason}</span>
                    </div>
                  )}
                </div>
              </div>

              <div className="md:text-right flex md:flex-col items-center md:items-end justify-between gap-2 flex-shrink-0 pt-2 md:pt-0 border-t md:border-t-0 border-slate-800">
                {getStatusBadge(log.deliveryStatus || log.status)}
                <div className="text-[11px] text-slate-400 flex items-center space-x-1 font-mono">
                  <Clock className="w-3 h-3 text-slate-500" />
                  <span>
                    {new Date(log.sentAt).toLocaleDateString([], { month: 'short', day: 'numeric' })}{' '}
                    {new Date(log.sentAt).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
                  </span>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

export default Notifications;
