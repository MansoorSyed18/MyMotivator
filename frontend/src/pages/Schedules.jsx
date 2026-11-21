import React, { useState, useEffect } from 'react';
import api from '../services/api';
import { 
  Calendar, 
  Plus, 
  Edit3, 
  Trash2, 
  Clock, 
  AlertCircle, 
  Check, 
  Mail, 
  X,
  Filter,
  Bell,
  Sparkles,
  Info,
  AlertTriangle,
  Volume2,
  CheckSquare,
  Square
} from 'lucide-react';
import { playSound, AVAILABLE_ALARM_SOUNDS } from '../services/alarmSoundService';

const DAYS_OF_WEEK = ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY'];
const SUPPORTED_PLACEHOLDERS = ['{taskName}', '{taskDate}', '{startTime}', '{endTime}', '{category}', '{status}', '{description}'];

const Schedules = () => {
  const [activities, setActivities] = useState([]);
  const [loading, setLoading] = useState(true);
  const [modalOpen, setModalOpen] = useState(false);
  const [editingActivity, setEditingActivity] = useState(null);
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [filterType, setFilterType] = useState('ALL');

  // Bulk Selection and Deletion State
  const [selectedIds, setSelectedIds] = useState([]);
  const [confirmBulkModal, setConfirmBulkModal] = useState(false);
  const [bulkDeleting, setBulkDeleting] = useState(false);
  const [statusToast, setStatusToast] = useState(null);

  // Form State
  const [formData, setFormData] = useState({
    title: '',
    description: '',
    category: 'Work',
    priority: 'MEDIUM',
    scheduleType: 'FIXED_WEEKLY',
    daysOfWeek: ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY'],
    startTime: '09:00',
    endTime: '10:00',
    startDate: '',
    endDate: '',
    emailAlert: true,
    emailRecipientType: 'COMMON', // 'COMMON' or 'CUSTOM'
    customRecipientEmail: '',
    notifyOnMissed: true,
    notifyOnUpcoming: false,
    notifyOnCompletion: false,
    notifyOnLateCompletion: false,
    reminderMinutesBefore: 15,
    alarmEnabled: false,
    alarmMinutesBefore: 0,
    alarmSound: 'gentle_chime',
    customMissedTemplate: '',
    customUpcomingTemplate: '',
    customCompletedTemplate: '',
    customLateTemplate: '',
    templateMode: 'DEFAULT', // 'DEFAULT' or 'CUSTOM'
    activeTemplateTab: 'MISSED' // 'MISSED', 'UPCOMING', 'COMPLETED', 'LATE'
  });

  const fetchActivities = async () => {
    try {
      setLoading(true);
      const res = await api.get('/activities');
      setActivities(res.data);
    } catch (err) {
      console.error('Failed to load activities', err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchActivities();
  }, []);

  const openCreateModal = () => {
    setEditingActivity(null);
    setFormData({
      title: '',
      description: '',
      category: 'Work',
      priority: 'MEDIUM',
      scheduleType: 'FIXED_WEEKLY',
      daysOfWeek: ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY'],
      startTime: '09:00',
      endTime: '10:00',
      startDate: '',
      endDate: '',
      emailAlert: true,
      emailRecipientType: 'COMMON',
      customRecipientEmail: '',
      notifyOnMissed: true,
      notifyOnUpcoming: false,
      notifyOnCompletion: false,
      notifyOnLateCompletion: false,
      reminderMinutesBefore: 15,
      alarmEnabled: false,
      alarmMinutesBefore: 0,
      alarmSound: 'gentle_chime',
      customMissedTemplate: '',
      customUpcomingTemplate: '',
      customCompletedTemplate: '',
      customLateTemplate: '',
      templateMode: 'DEFAULT',
      activeTemplateTab: 'MISSED'
    });
    setError('');
    setModalOpen(true);
  };

  const openEditModal = (activity) => {
    setEditingActivity(activity);
    const days = activity.daysOfWeek ? activity.daysOfWeek.split(',').map((d) => d.trim()) : [];
    const hasCustomTemplates = !!(
      activity.customMissedTemplate ||
      activity.customUpcomingTemplate ||
      activity.customCompletedTemplate ||
      activity.customLateTemplate
    );

    setFormData({
      title: activity.title,
      description: activity.description || '',
      category: activity.category || 'General',
      priority: activity.priority || 'MEDIUM',
      scheduleType: activity.scheduleType || 'FIXED_WEEKLY',
      daysOfWeek: days,
      startTime: activity.startTime ? activity.startTime.substring(0, 5) : '09:00',
      endTime: activity.endTime ? activity.endTime.substring(0, 5) : '10:00',
      startDate: activity.startDate || '',
      endDate: activity.endDate || '',
      emailAlert: activity.emailAlert ?? true,
      emailRecipientType: activity.emailRecipientType || (activity.customRecipientEmail ? 'CUSTOM' : 'COMMON'),
      customRecipientEmail: activity.customRecipientEmail || '',
      notifyOnMissed: activity.notifyOnMissed ?? true,
      notifyOnUpcoming: activity.notifyOnUpcoming ?? false,
      notifyOnCompletion: activity.notifyOnCompletion ?? false,
      notifyOnLateCompletion: activity.notifyOnLateCompletion ?? false,
      reminderMinutesBefore: activity.reminderMinutesBefore || 15,
      alarmEnabled: activity.alarmEnabled ?? false,
      alarmMinutesBefore: activity.alarmMinutesBefore ?? 0,
      alarmSound: activity.alarmSound || 'gentle_chime',
      customMissedTemplate: activity.customMissedTemplate || '',
      customUpcomingTemplate: activity.customUpcomingTemplate || '',
      customCompletedTemplate: activity.customCompletedTemplate || '',
      customLateTemplate: activity.customLateTemplate || '',
      templateMode: hasCustomTemplates ? 'CUSTOM' : 'DEFAULT',
      activeTemplateTab: 'MISSED'
    });
    setError('');
    setModalOpen(true);
  };

  const handleToggleDay = (day) => {
    setFormData((prev) => {
      const exists = prev.daysOfWeek.includes(day);
      if (exists) {
        return { ...prev, daysOfWeek: prev.daysOfWeek.filter((d) => d !== day) };
      } else {
        return { ...prev, daysOfWeek: [...prev.daysOfWeek, day] };
      }
    });
  };

  const validateTemplatePlaceholders = (text) => {
    if (!text) return null;
    const matches = text.match(/\{([a-zA-Z0-9_]+)\}/g) || [];
    for (const match of matches) {
      if (!SUPPORTED_PLACEHOLDERS.includes(match)) {
        return `Unsupported placeholder: ${match}. Supported: ${SUPPORTED_PLACEHOLDERS.join(', ')}`;
      }
    }
    if (text.length > 1000) {
      return 'Template exceeds 1000 characters limit.';
    }
    return null;
  };

  const insertPlaceholder = (ph) => {
    const keyMap = {
      MISSED: 'customMissedTemplate',
      UPCOMING: 'customUpcomingTemplate',
      COMPLETED: 'customCompletedTemplate',
      LATE: 'customLateTemplate'
    };
    const field = keyMap[formData.activeTemplateTab];
    setFormData((prev) => ({
      ...prev,
      [field]: (prev[field] || '') + ph
    }));
  };

  const getActiveTemplateValue = () => {
    switch (formData.activeTemplateTab) {
      case 'MISSED': return formData.customMissedTemplate;
      case 'UPCOMING': return formData.customUpcomingTemplate;
      case 'COMPLETED': return formData.customCompletedTemplate;
      case 'LATE': return formData.customLateTemplate;
      default: return '';
    }
  };

  const setActiveTemplateValue = (val) => {
    const keyMap = {
      MISSED: 'customMissedTemplate',
      UPCOMING: 'customUpcomingTemplate',
      COMPLETED: 'customCompletedTemplate',
      LATE: 'customLateTemplate'
    };
    const field = keyMap[formData.activeTemplateTab];
    setFormData((prev) => ({ ...prev, [field]: val }));
  };

  const getLivePreview = () => {
    const rawTemplate = getActiveTemplateValue();
    const taskName = formData.title.trim() || 'Reading a book';
    const taskDate = new Date().toLocaleDateString('en-GB', { day: 'numeric', month: 'long', year: 'numeric' });
    const startTime = formData.startTime ? `${formData.startTime}` : '8:00 PM';
    const endTime = formData.endTime ? `${formData.endTime}` : '8:30 PM';
    const category = formData.category || 'Study';
    const description = formData.description || 'Chapter 2 and 3 of Atomic Habits';
    const statusMap = {
      MISSED: 'MISSED',
      UPCOMING: 'PENDING',
      COMPLETED: 'COMPLETED',
      LATE: 'LATE_COMPLETED'
    };
    const status = statusMap[formData.activeTemplateTab];

    if (!rawTemplate || !rawTemplate.trim()) {
      switch (formData.activeTemplateTab) {
        case 'UPCOMING':
          return `Hey! Your ${taskName} session is scheduled to start at ${startTime} on ${taskDate}. Get ready!`;
        case 'MISSED':
          return `Hey! You missed your scheduled activity: ${taskName}. You planned to complete it today (${taskDate}) between ${startTime} and ${endTime}, but it wasn't marked as completed. Don't worry! Stay consistent and try again in your next scheduled session.`;
        case 'COMPLETED':
          return `Great job! You completed your ${taskName} session today (${taskDate}). Keep up the consistency and continue crushing your goals!`;
        case 'LATE':
          return `Well done! You completed ${taskName}, even though it was later than scheduled. Consistency matters, and every session counts!`;
        default:
          return '';
      }
    }

    return rawTemplate
      .replace(/\{taskName\}/g, taskName)
      .replace(/\{taskDate\}/g, taskDate)
      .replace(/\{startTime\}/g, startTime)
      .replace(/\{endTime\}/g, endTime)
      .replace(/\{category\}/g, category)
      .replace(/\{status\}/g, status)
      .replace(/\{description\}/g, description);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!formData.title.trim()) {
      setError('Please provide an activity title');
      return;
    }
    if (!formData.startTime || !formData.endTime) {
      setError('Please provide start and end times');
      return;
    }
    if (formData.endTime <= formData.startTime) {
      setError('End time must be after Start time');
      return;
    }
    if (formData.scheduleType === 'TEMPORARY' && (!formData.startDate || !formData.endDate)) {
      setError('Temporary schedules require a Start Date and End Date');
      return;
    }

    // Validate templates
    for (const tpl of [
      formData.customMissedTemplate,
      formData.customUpcomingTemplate,
      formData.customCompletedTemplate,
      formData.customLateTemplate
    ]) {
      const tplErr = validateTemplatePlaceholders(tpl);
      if (tplErr) {
        setError(tplErr);
        return;
      }
    }

    // Validate custom email address when CUSTOM is selected
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (formData.emailAlert && formData.emailRecipientType === 'CUSTOM') {
      const trimmed = formData.customRecipientEmail ? formData.customRecipientEmail.trim() : '';
      if (!trimmed) {
        setError('Please enter a custom recipient email address or switch to Common account email');
        return;
      }
      if (!emailRegex.test(trimmed)) {
        setError('Please provide a valid custom recipient email address (e.g. name@example.com)');
        return;
      }
    }

    const payload = {
      ...formData,
      daysOfWeek: formData.daysOfWeek.join(','),
      startTime: formData.startTime.length === 5 ? `${formData.startTime}:00` : formData.startTime,
      endTime: formData.endTime.length === 5 ? `${formData.endTime}:00` : formData.endTime,
      startDate: formData.startDate || null,
      endDate: formData.endDate || null,
      emailAlert: formData.emailAlert,
      emailRecipientType: formData.emailAlert ? formData.emailRecipientType : 'COMMON',
      customRecipientEmail: (formData.emailAlert && formData.emailRecipientType === 'CUSTOM' && formData.customRecipientEmail)
        ? formData.customRecipientEmail.trim()
        : null,
      customMissedTemplate: formData.templateMode === 'CUSTOM' ? formData.customMissedTemplate : null,
      customUpcomingTemplate: formData.templateMode === 'CUSTOM' ? formData.customUpcomingTemplate : null,
      customCompletedTemplate: formData.templateMode === 'CUSTOM' ? formData.customCompletedTemplate : null,
      customLateTemplate: formData.templateMode === 'CUSTOM' ? formData.customLateTemplate : null
    };

    try {
      setSubmitting(true);
      setError('');
      if (editingActivity) {
        await api.put(`/activities/${editingActivity.id}`, payload);
      } else {
        await api.post('/activities', payload);
      }
      setModalOpen(false);
      fetchActivities();
    } catch (err) {
      console.error('Failed to save activity', err);
      setError(err.response?.data?.message || 'Failed to save activity schedule');
    } finally {
      setSubmitting(false);
    }
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Are you sure you want to deactivate this schedule? Past records will remain safe.')) {
      return;
    }
    try {
      await api.delete(`/activities/${id}`);
      setSelectedIds((prev) => prev.filter((item) => item !== id));
      setStatusToast({
        type: 'SUCCESS',
        text: 'Schedule deactivated successfully. Past records preserved.'
      });
      fetchActivities();
      setTimeout(() => setStatusToast(null), 4000);
    } catch (err) {
      console.error('Failed to delete activity', err);
      setStatusToast({
        type: 'ERROR',
        text: 'Failed to delete activity schedule.'
      });
      setTimeout(() => setStatusToast(null), 4000);
    }
  };

  const handleToggleSelect = (id) => {
    setSelectedIds((prev) =>
      prev.includes(id) ? prev.filter((item) => item !== id) : [...prev, id]
    );
  };

  const handleSelectAll = () => {
    if (selectedIds.length === filteredActivities.length && filteredActivities.length > 0) {
      setSelectedIds([]);
    } else {
      setSelectedIds(filteredActivities.map((act) => act.id));
    }
  };

  const handleBulkDelete = async () => {
    if (selectedIds.length === 0) return;
    try {
      setBulkDeleting(true);
      const res = await api.post('/activities/bulk-delete', { ids: selectedIds });
      setSelectedIds([]);
      setConfirmBulkModal(false);
      setStatusToast({
        type: 'SUCCESS',
        text: res.data?.message || 'Selected schedules deleted successfully.'
      });
      fetchActivities();
      setTimeout(() => setStatusToast(null), 5000);
    } catch (err) {
      console.error('Bulk deletion failed', err);
      setStatusToast({
        type: 'ERROR',
        text: err.response?.data?.message || 'Failed to delete selected schedules.'
      });
      setTimeout(() => setStatusToast(null), 5000);
    } finally {
      setBulkDeleting(false);
    }
  };

  const filteredActivities = activities.filter((act) => {
    if (filterType === 'ALL') return true;
    return act.scheduleType === filterType;
  });

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {/* Header */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4 bg-slate-800/80 backdrop-blur-md p-5 rounded-2xl border border-slate-700/60 shadow-xl">
        <div>
          <div className="flex items-center space-x-2 text-xs font-semibold uppercase tracking-wider text-sky-400">
            <Calendar className="w-3.5 h-3.5" />
            <span>Routines & Schedules</span>
          </div>
          <h1 className="text-2xl sm:text-3xl font-extrabold text-white mt-1">
            Schedule Management
          </h1>
          <p className="text-slate-400 text-xs sm:text-sm mt-1">
            Configure recurring habits, flexible sessions, alarms, and automated notifications.
          </p>
        </div>

        <button
          onClick={openCreateModal}
          className="flex items-center space-x-2 px-4 py-2.5 bg-gradient-to-r from-sky-500 to-indigo-600 hover:from-sky-400 hover:to-indigo-500 text-white text-xs font-bold rounded-xl shadow-lg shadow-sky-500/20 transition-all self-start sm:self-auto"
        >
          <Plus className="w-4 h-4" />
          <span>New Schedule</span>
        </button>
      </div>

      {/* Operation Status Toast */}
      {statusToast && (
        <div className={`p-4 rounded-xl text-xs flex items-center justify-between border shadow-lg ${
          statusToast.type === 'SUCCESS'
            ? 'bg-emerald-950/40 text-emerald-300 border-emerald-500/40'
            : 'bg-rose-950/40 text-rose-300 border-rose-500/40'
        }`}>
          <div className="flex items-center space-x-2.5">
            {statusToast.type === 'SUCCESS' ? (
              <Check className="w-4 h-4 text-emerald-400 flex-shrink-0" />
            ) : (
              <AlertCircle className="w-4 h-4 text-rose-400 flex-shrink-0" />
            )}
            <span className="font-medium">{statusToast.text}</span>
          </div>
          <button
            onClick={() => setStatusToast(null)}
            className="text-slate-400 hover:text-white ml-3"
          >
            <X className="w-4 h-4" />
          </button>
        </div>
      )}

      {/* Filter Tabs & Bulk Actions Toolbar */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3 border-b border-slate-800 pb-3">
        <div className="flex items-center space-x-2">
          <Filter className="w-4 h-4 text-slate-500" />
          {['ALL', 'FIXED_WEEKLY', 'CUSTOMIZABLE', 'TEMPORARY'].map((type) => (
            <button
              key={type}
              onClick={() => setFilterType(type)}
              className={`text-xs font-semibold px-3 py-1.5 rounded-lg transition-colors ${
                filterType === type
                  ? 'bg-sky-500/20 text-sky-300 border border-sky-500/30'
                  : 'text-slate-400 hover:text-white'
              }`}
            >
              {type.replace('_', ' ')}
            </button>
          ))}
        </div>

        {/* Bulk Action Controls */}
        {filteredActivities.length > 0 && (
          <div className="flex items-center space-x-3 text-xs">
            <label className="flex items-center space-x-2 text-slate-300 cursor-pointer select-none">
              <input
                type="checkbox"
                checked={selectedIds.length === filteredActivities.length && filteredActivities.length > 0}
                onChange={handleSelectAll}
                className="w-4 h-4 rounded bg-slate-900 border-slate-700 text-sky-500 focus:ring-0 cursor-pointer"
              />
              <span className="font-medium">
                {selectedIds.length === filteredActivities.length && filteredActivities.length > 0
                  ? 'Deselect All'
                  : 'Select All'}
              </span>
            </label>

            {selectedIds.length > 0 && (
              <>
                <span className="text-sky-400 font-bold bg-sky-500/10 px-2 py-0.5 rounded-md border border-sky-500/20">
                  {selectedIds.length} selected
                </span>
                <button
                  onClick={() => setConfirmBulkModal(true)}
                  className="flex items-center space-x-1.5 px-3 py-1.5 bg-rose-500/20 hover:bg-rose-500/30 text-rose-300 border border-rose-500/40 rounded-xl font-bold transition-all shadow-md shadow-rose-500/10"
                >
                  <Trash2 className="w-3.5 h-3.5" />
                  <span>Delete Selected</span>
                </button>
              </>
            )}
          </div>
        )}
      </div>

      {/* Activities Grid */}
      {loading ? (
        <div className="p-16 text-center text-slate-400">
          <div className="w-8 h-8 border-4 border-sky-500 border-t-transparent rounded-full animate-spin mx-auto mb-3" />
          <p className="text-sm">Loading activity schedules...</p>
        </div>
      ) : filteredActivities.length === 0 ? (
        <div className="bg-slate-800/40 border border-dashed border-slate-700 rounded-2xl p-12 text-center">
          <Calendar className="w-12 h-12 text-slate-600 mx-auto mb-3" />
          <h3 className="text-base font-semibold text-slate-300">No schedules found</h3>
          <p className="text-slate-500 text-sm mt-1">
            {filterType === 'ALL'
              ? 'Get started by creating your first scheduled activity!'
              : `No schedules match the '${filterType}' filter.`}
          </p>
          <button
            onClick={openCreateModal}
            className="mt-4 inline-flex items-center space-x-2 px-4 py-2 bg-sky-500 hover:bg-sky-400 text-white text-xs font-bold rounded-xl shadow transition-all"
          >
            <Plus className="w-4 h-4" />
            <span>Add Schedule</span>
          </button>
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {filteredActivities.map((act) => {
            const days = act.daysOfWeek
              ? act.daysOfWeek.split(',').map((d) => d.trim().substring(0, 3).toUpperCase())
              : [];
            const hasCustomTemplate = !!(act.customMissedTemplate || act.customUpcomingTemplate || act.customCompletedTemplate || act.customLateTemplate);

            const isSelected = selectedIds.includes(act.id);

            return (
              <div
                key={act.id}
                className={`backdrop-blur-md rounded-2xl border p-5 flex flex-col justify-between transition-all shadow-lg ${
                  isSelected
                    ? 'bg-slate-800/95 border-sky-500 ring-2 ring-sky-500/30 shadow-sky-500/10'
                    : 'bg-slate-800/70 border-slate-700/60 hover:border-slate-600'
                }`}
              >
                <div>
                  <div className="flex items-start justify-between gap-2 mb-2">
                    <div className="flex items-center space-x-2.5">
                      <input
                        type="checkbox"
                        checked={isSelected}
                        onChange={() => handleToggleSelect(act.id)}
                        className="w-4 h-4 rounded bg-slate-900 border-slate-700 text-sky-500 focus:ring-0 cursor-pointer"
                        title="Select schedule for bulk deletion"
                      />
                      <span className={`text-[10px] uppercase font-bold tracking-wider px-2 py-0.5 rounded-md border ${
                        act.scheduleType === 'FIXED_WEEKLY'
                          ? 'bg-sky-500/10 text-sky-400 border-sky-500/30'
                          : act.scheduleType === 'TEMPORARY'
                          ? 'bg-purple-500/10 text-purple-400 border-purple-500/30'
                          : 'bg-indigo-500/10 text-indigo-400 border-indigo-500/30'
                      }`}>
                        {act.scheduleType.replace('_', ' ')}
                      </span>
                    </div>

                    <span className={`text-[10px] uppercase font-bold tracking-wider px-2 py-0.5 rounded-md border ${
                      act.priority === 'HIGH'
                        ? 'bg-rose-500/10 text-rose-400 border-rose-500/30'
                        : act.priority === 'MEDIUM'
                        ? 'bg-amber-500/10 text-amber-400 border-amber-500/30'
                        : 'bg-slate-700/50 text-slate-400 border-slate-600'
                    }`}>
                      {act.priority}
                    </span>
                  </div>

                  <h3 className="text-lg font-bold text-white mb-1">{act.title}</h3>
                  {act.category && (
                    <span className="text-xs text-sky-400/90 font-medium">{act.category}</span>
                  )}
                  {act.description && (
                    <p className="text-xs text-slate-400 mt-2 line-clamp-2">{act.description}</p>
                  )}

                  {/* Time Window */}
                  <div className="mt-4 flex items-center space-x-2 text-xs font-mono text-slate-300 bg-slate-900/60 px-3 py-2 rounded-xl border border-slate-700/50">
                    <Clock className="w-3.5 h-3.5 text-sky-400" />
                    <span>{act.startTime?.substring(0, 5)} - {act.endTime?.substring(0, 5)}</span>
                  </div>

                  {/* Recurring Days */}
                  {act.scheduleType !== 'TEMPORARY' && (
                    <div className="mt-3 flex flex-wrap gap-1">
                      {['MON', 'TUE', 'WED', 'THU', 'FRI', 'SAT', 'SUN'].map((day) => {
                        const isSelected = days.includes(day);
                        return (
                          <span
                            key={day}
                            className={`text-[9px] font-bold px-1.5 py-0.5 rounded ${
                              isSelected
                                ? 'bg-sky-500/20 text-sky-300 border border-sky-500/30'
                                : 'bg-slate-900/40 text-slate-600 border border-slate-800'
                            }`}
                          >
                            {day}
                          </span>
                        );
                      })}
                    </div>
                  )}

                  {/* Date range for temporary */}
                  {act.scheduleType === 'TEMPORARY' && act.startDate && (
                    <div className="mt-3 text-[11px] text-purple-300 font-mono bg-purple-950/20 p-2 rounded-lg border border-purple-500/20">
                      Date Range: {act.startDate} to {act.endDate}
                    </div>
                  )}

                  {/* Alert Channel Badge & Preferences Preview */}
                  <div className="mt-4 pt-3 border-t border-slate-700/50 flex flex-wrap items-center justify-between gap-2 text-xs text-slate-400">
                    <div className="flex items-center space-x-1.5">
                      <span className="text-[11px] text-slate-500">Email:</span>
                      {act.emailAlert ? (
                        <span 
                          className="flex items-center space-x-1 text-[11px] font-semibold text-sky-400 bg-sky-500/10 border border-sky-500/20 px-2 py-0.5 rounded-md"
                          title={act.emailRecipientType === 'CUSTOM' ? `Custom: ${act.customRecipientEmail}` : 'Common account email'}
                        >
                          <Mail className="w-3.5 h-3.5" />
                          <span>{act.emailRecipientType === 'CUSTOM' ? 'Custom' : 'Common'}</span>
                        </span>
                      ) : (
                        <span className="text-[11px] text-slate-600 font-medium">Off</span>
                      )}
                    </div>

                    {act.alarmEnabled && (
                      <span className="text-[10px] font-bold px-2 py-0.5 rounded-md bg-amber-500/15 text-amber-300 border border-amber-500/30 flex items-center space-x-1">
                        <Volume2 className="w-3 h-3 text-amber-400" />
                        <span>Alarm ({act.alarmMinutesBefore === 0 ? 'at start' : `${act.alarmMinutesBefore}m prior`})</span>
                      </span>
                    )}

                    {hasCustomTemplate && (
                      <span className="text-[10px] font-bold px-2 py-0.5 rounded-full bg-indigo-500/15 text-indigo-300 border border-indigo-500/30 flex items-center space-x-1">
                        <Sparkles className="w-3 h-3 text-indigo-400" />
                        <span>Custom Template</span>
                      </span>
                    )}
                  </div>
                </div>

                {/* Card Actions */}
                <div className="mt-5 pt-3 border-t border-slate-700/50 flex items-center justify-end space-x-2">
                  <button
                    onClick={() => openEditModal(act)}
                    className="p-2 text-slate-400 hover:text-sky-400 hover:bg-slate-700/50 rounded-lg transition-colors"
                    title="Edit Schedule"
                  >
                    <Edit3 className="w-4 h-4" />
                  </button>
                  <button
                    onClick={() => handleDelete(act.id)}
                    className="p-2 text-slate-400 hover:text-rose-400 hover:bg-rose-500/10 rounded-lg transition-colors"
                    title="Delete Activity"
                  >
                    <Trash2 className="w-4 h-4" />
                  </button>
                </div>
              </div>
            );
          })}
        </div>
      )}

      {/* Confirmation Modal for Bulk Deletion */}
      {confirmBulkModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-slate-950/80 backdrop-blur-sm animate-in fade-in duration-150">
          <div className="bg-slate-900 border border-slate-700/80 rounded-2xl p-6 max-w-md w-full shadow-2xl space-y-4">
            <div className="flex items-center space-x-3 text-rose-400">
              <div className="w-10 h-10 rounded-xl bg-rose-500/10 border border-rose-500/30 flex items-center justify-center flex-shrink-0">
                <AlertTriangle className="w-5 h-5 text-rose-400" />
              </div>
              <div>
                <h3 className="text-base font-bold text-white">Confirm Bulk Deletion</h3>
                <p className="text-xs text-slate-400">Action cannot be undone directly</p>
              </div>
            </div>

            <p className="text-xs text-slate-300 leading-relaxed">
              Are you sure you want to deactivate <span className="font-bold text-white">{selectedIds.length}</span> selected schedule(s)?
            </p>

            <div className="p-3 bg-slate-950/70 rounded-xl border border-slate-800 text-[11px] text-slate-400 space-y-1.5">
              <p className="text-emerald-400 font-bold flex items-center space-x-1">
                <Check className="w-3.5 h-3.5" />
                <span>Zero-Data Loss Guarantee:</span>
              </p>
              <p className="text-slate-300">• Past completed & missed task records remain 100% preserved.</p>
              <p className="text-slate-300">• Heatmap consistency and productivity streak history are unchanged.</p>
              <p className="text-slate-300">• Future unstarted occurrences are cleanly discarded.</p>
            </div>

            <div className="flex items-center justify-end space-x-3 pt-2">
              <button
                type="button"
                onClick={() => setConfirmBulkModal(false)}
                disabled={bulkDeleting}
                className="px-4 py-2 bg-slate-800 hover:bg-slate-700 text-slate-300 text-xs font-semibold rounded-xl transition-colors disabled:opacity-50"
              >
                Cancel
              </button>
              <button
                type="button"
                onClick={handleBulkDelete}
                disabled={bulkDeleting}
                className="px-4 py-2 bg-rose-600 hover:bg-rose-500 text-white text-xs font-bold rounded-xl shadow-lg shadow-rose-600/30 transition-all flex items-center space-x-2 disabled:opacity-50"
              >
                <Trash2 className="w-3.5 h-3.5" />
                <span>{bulkDeleting ? 'Deactivating...' : `Delete ${selectedIds.length} Schedule(s)`}</span>
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Create / Edit Modal */}
      {modalOpen && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-slate-950/80 backdrop-blur-sm overflow-y-auto">
          <div className="bg-slate-900 border border-slate-800 rounded-2xl max-w-2xl w-full p-6 shadow-2xl relative my-8 max-h-[90vh] overflow-y-auto">
            <div className="flex items-center justify-between pb-4 border-b border-slate-800">
              <h3 className="text-lg font-bold text-white flex items-center space-x-2">
                <Calendar className="w-5 h-5 text-sky-400" />
                <span>{editingActivity ? 'Edit Activity Schedule' : 'Create New Activity Schedule'}</span>
              </h3>
              <button
                onClick={() => setModalOpen(false)}
                className="p-1 text-slate-400 hover:text-white rounded-lg"
              >
                <X className="w-5 h-5" />
              </button>
            </div>

            {error && (
              <div className="my-4 p-3 rounded-xl bg-rose-500/10 border border-rose-500/30 text-rose-400 text-xs flex items-center space-x-2">
                <AlertCircle className="w-4 h-4 flex-shrink-0" />
                <span>{error}</span>
              </div>
            )}

            <form onSubmit={handleSubmit} className="space-y-5 mt-4">
              {/* Section 1: Basic Activity Details */}
              <div className="space-y-4">
                <div>
                  <label className="block text-xs font-semibold text-slate-300 uppercase tracking-wider mb-1.5">
                    Activity Title *
                  </label>
                  <input
                    type="text"
                    value={formData.title}
                    onChange={(e) => setFormData({ ...formData, title: e.target.value })}
                    placeholder="e.g. Reading a book, Evening Cardio & Fitness"
                    className="w-full px-3.5 py-2 bg-slate-950 border border-slate-700 rounded-xl text-slate-100 placeholder-slate-500 focus:outline-none focus:border-sky-500 text-sm"
                    required
                  />
                </div>

                <div className="grid grid-cols-2 gap-3">
                  <div>
                    <label className="block text-xs font-semibold text-slate-300 uppercase tracking-wider mb-1.5">
                      Category
                    </label>
                    <select
                      value={formData.category}
                      onChange={(e) => setFormData({ ...formData, category: e.target.value })}
                      className="w-full px-3 py-2 bg-slate-950 border border-slate-700 rounded-xl text-slate-100 focus:outline-none focus:border-sky-500 text-sm"
                    >
                      <option value="Work">Work</option>
                      <option value="Study">Study</option>
                      <option value="Health">Health / Fitness</option>
                      <option value="Routine">Daily Routine</option>
                      <option value="Personal">Personal</option>
                    </select>
                  </div>

                  <div>
                    <label className="block text-xs font-semibold text-slate-300 uppercase tracking-wider mb-1.5">
                      Priority
                    </label>
                    <select
                      value={formData.priority}
                      onChange={(e) => setFormData({ ...formData, priority: e.target.value })}
                      className="w-full px-3 py-2 bg-slate-950 border border-slate-700 rounded-xl text-slate-100 focus:outline-none focus:border-sky-500 text-sm"
                    >
                      <option value="LOW">Low</option>
                      <option value="MEDIUM">Medium</option>
                      <option value="HIGH">High</option>
                    </select>
                  </div>
                </div>

                <div>
                  <label className="block text-xs font-semibold text-slate-300 uppercase tracking-wider mb-1.5">
                    Schedule Type
                  </label>
                  <select
                    value={formData.scheduleType}
                    onChange={(e) => setFormData({ ...formData, scheduleType: e.target.value })}
                    className="w-full px-3 py-2 bg-slate-950 border border-slate-700 rounded-xl text-slate-100 focus:outline-none focus:border-sky-500 text-sm"
                  >
                    <option value="FIXED_WEEKLY">Fixed Weekly (Standard every week)</option>
                    <option value="CUSTOMIZABLE">Customizable (Specific selected days)</option>
                    <option value="TEMPORARY">Temporary (Date-bounded override)</option>
                  </select>
                </div>

                {/* Time Range */}
                <div className="grid grid-cols-2 gap-3">
                  <div>
                    <label className="block text-xs font-semibold text-slate-300 uppercase tracking-wider mb-1.5">
                      Start Time *
                    </label>
                    <input
                      type="time"
                      value={formData.startTime}
                      onChange={(e) => setFormData({ ...formData, startTime: e.target.value })}
                      className="w-full px-3 py-2 bg-slate-950 border border-slate-700 rounded-xl text-slate-100 text-sm focus:outline-none focus:border-sky-500"
                      required
                    />
                  </div>

                  <div>
                    <label className="block text-xs font-semibold text-slate-300 uppercase tracking-wider mb-1.5">
                      End Time *
                    </label>
                    <input
                      type="time"
                      value={formData.endTime}
                      onChange={(e) => setFormData({ ...formData, endTime: e.target.value })}
                      className="w-full px-3 py-2 bg-slate-950 border border-slate-700 rounded-xl text-slate-100 text-sm focus:outline-none focus:border-sky-500"
                      required
                    />
                  </div>
                </div>

                {/* Days of week selector for Fixed or Customizable */}
                {formData.scheduleType !== 'TEMPORARY' && (
                  <div>
                    <label className="block text-xs font-semibold text-slate-300 uppercase tracking-wider mb-1.5">
                      Active Days of the Week
                    </label>
                    <div className="grid grid-cols-7 gap-1.5">
                      {DAYS_OF_WEEK.map((day) => {
                        const isSelected = formData.daysOfWeek.includes(day);
                        return (
                          <button
                            key={day}
                            type="button"
                            onClick={() => handleToggleDay(day)}
                            className={`py-2 text-[10px] font-bold rounded-lg border transition-all ${
                              isSelected
                                ? 'bg-sky-500 text-white border-sky-400 shadow-md shadow-sky-500/20'
                                : 'bg-slate-950 text-slate-400 border-slate-800 hover:border-slate-700'
                            }`}
                          >
                            {day.substring(0, 3)}
                          </button>
                        );
                      })}
                    </div>
                  </div>
                )}

                {/* Temporary Schedule Date Range */}
                {formData.scheduleType === 'TEMPORARY' && (
                  <div className="grid grid-cols-2 gap-3">
                    <div>
                      <label className="block text-xs font-semibold text-slate-300 uppercase tracking-wider mb-1.5">
                        Start Date *
                      </label>
                      <input
                        type="date"
                        value={formData.startDate}
                        onChange={(e) => setFormData({ ...formData, startDate: e.target.value })}
                        className="w-full px-3 py-2 bg-slate-950 border border-slate-700 rounded-xl text-slate-100 text-sm focus:outline-none focus:border-sky-500"
                        required={formData.scheduleType === 'TEMPORARY'}
                      />
                    </div>

                    <div>
                      <label className="block text-xs font-semibold text-slate-300 uppercase tracking-wider mb-1.5">
                        End Date *
                      </label>
                      <input
                        type="date"
                        value={formData.endDate}
                        onChange={(e) => setFormData({ ...formData, endDate: e.target.value })}
                        className="w-full px-3 py-2 bg-slate-950 border border-slate-700 rounded-xl text-slate-100 text-sm focus:outline-none focus:border-sky-500"
                        required={formData.scheduleType === 'TEMPORARY'}
                      />
                    </div>
                  </div>
                )}

                <div>
                  <label className="block text-xs font-semibold text-slate-300 uppercase tracking-wider mb-1.5">
                    Description / Notes (Optional)
                  </label>
                  <textarea
                    rows="2"
                    value={formData.description}
                    onChange={(e) => setFormData({ ...formData, description: e.target.value })}
                    placeholder="Additional instructions or notes..."
                    className="w-full px-3.5 py-2 bg-slate-950 border border-slate-700 rounded-xl text-slate-100 placeholder-slate-500 focus:outline-none focus:border-sky-500 text-sm"
                  />
                </div>
              </div>

              {/* Section 2: Email Notification Preferences */}
              <div className="pt-4 border-t border-slate-800 space-y-4">
                <div className="flex items-center space-x-2">
                  <Bell className="w-4 h-4 text-sky-400" />
                  <h4 className="text-sm font-bold text-white uppercase tracking-wider">
                    Notification Message Preferences
                  </h4>
                </div>

                {/* Event Notification Toggles */}
                <div className="bg-slate-950/80 p-4 rounded-xl border border-slate-800 space-y-3">
                  <span className="text-xs font-semibold text-slate-300 block">Automatic Event Triggers</span>
                  <div className="grid grid-cols-1 sm:grid-cols-2 gap-2.5">
                    <label className="flex items-center space-x-2.5 text-xs text-slate-300 cursor-pointer">
                      <input
                        type="checkbox"
                        checked={formData.notifyOnMissed}
                        onChange={(e) => setFormData({ ...formData, notifyOnMissed: e.target.checked })}
                        className="rounded bg-slate-900 border-slate-700 text-sky-500 focus:ring-0"
                      />
                      <span>Task Missed Alert (Automatic)</span>
                    </label>

                    <label className="flex items-center space-x-2.5 text-xs text-slate-300 cursor-pointer">
                      <input
                        type="checkbox"
                        checked={formData.notifyOnUpcoming}
                        onChange={(e) => setFormData({ ...formData, notifyOnUpcoming: e.target.checked })}
                        className="rounded bg-slate-900 border-slate-700 text-sky-500 focus:ring-0"
                      />
                      <span>Upcoming Reminder</span>
                    </label>

                    <label className="flex items-center space-x-2.5 text-xs text-slate-300 cursor-pointer">
                      <input
                        type="checkbox"
                        checked={formData.notifyOnCompletion}
                        onChange={(e) => setFormData({ ...formData, notifyOnCompletion: e.target.checked })}
                        className="rounded bg-slate-900 border-slate-700 text-sky-500 focus:ring-0"
                      />
                      <span>Task Completed (Optional)</span>
                    </label>

                    <label className="flex items-center space-x-2.5 text-xs text-slate-300 cursor-pointer">
                      <input
                        type="checkbox"
                        checked={formData.notifyOnLateCompletion}
                        onChange={(e) => setFormData({ ...formData, notifyOnLateCompletion: e.target.checked })}
                        className="rounded bg-slate-900 border-slate-700 text-sky-500 focus:ring-0"
                      />
                      <span>Late Completion (Optional)</span>
                    </label>
                  </div>

                  {formData.notifyOnUpcoming && (
                    <div className="pt-2 flex items-center space-x-3 text-xs text-slate-400">
                      <span>Remind me</span>
                      <input
                        type="number"
                        min="5"
                        max="120"
                        value={formData.reminderMinutesBefore}
                        onChange={(e) => setFormData({ ...formData, reminderMinutesBefore: parseInt(e.target.value) || 15 })}
                        className="w-16 px-2 py-1 bg-slate-900 border border-slate-700 rounded-lg text-white text-center"
                      />
                      <span>minutes before start time</span>
                    </div>
                  )}
                </div>

                {/* Email Delivery & Recipient Routing */}
                <div className="bg-slate-950/80 p-4 rounded-xl border border-slate-800 space-y-4">
                  <div>
                    <span className="text-xs font-semibold text-slate-300 block">Email Delivery & Recipient Routing</span>
                    <span className="text-[11px] text-slate-500">Enable automated Gmail notifications and configure common or custom email recipients.</span>
                  </div>

                  {/* Channel Checkbox */}
                  <div>
                    <label className={`flex items-center space-x-2 border p-2.5 rounded-xl cursor-pointer transition-all ${
                      formData.emailAlert
                        ? 'bg-sky-500/10 border-sky-500/40 text-sky-300'
                        : 'bg-slate-900/60 border-slate-800 text-slate-400'
                    }`}>
                      <input
                        type="checkbox"
                        checked={formData.emailAlert}
                        onChange={(e) => setFormData({ ...formData, emailAlert: e.target.checked })}
                        className="rounded bg-slate-900 border-slate-700 text-sky-500 focus:ring-0"
                      />
                      <Mail className="w-4 h-4 text-sky-400" />
                      <span className="text-xs font-semibold">Enable Email Notifications (Gmail SMTP)</span>
                    </label>
                  </div>

                  {/* Email Recipient Selection */}
                  {formData.emailAlert && (
                    <div className="p-3 rounded-xl bg-slate-900/80 border border-slate-800/80 space-y-3">
                      <div className="flex items-center justify-between">
                        <div className="flex items-center space-x-2 text-xs font-semibold text-sky-400">
                          <Mail className="w-3.5 h-3.5" />
                          <span>Recipient Email Routing</span>
                        </div>
                        <span className="text-[10px] text-slate-400">Per-schedule recipient selection</span>
                      </div>

                      <div className="grid grid-cols-1 sm:grid-cols-2 gap-2 text-xs">
                        <label className={`flex items-start space-x-2 p-2.5 rounded-xl border cursor-pointer transition-all ${
                          formData.emailRecipientType === 'COMMON'
                            ? 'bg-sky-500/10 border-sky-500/30 text-white'
                            : 'bg-slate-950 border-slate-800 text-slate-400 hover:text-slate-200'
                        }`}>
                          <input
                            type="radio"
                            name="emailRecipientType"
                            checked={formData.emailRecipientType === 'COMMON'}
                            onChange={() => setFormData({ ...formData, emailRecipientType: 'COMMON' })}
                            className="mt-0.5 text-sky-500 focus:ring-0"
                          />
                          <div>
                            <span className="font-semibold block text-slate-200">Common account email (Default)</span>
                            <span className="text-[10px] text-slate-400">Routes to your saved account common notification email</span>
                          </div>
                        </label>

                        <label className={`flex items-start space-x-2 p-2.5 rounded-xl border cursor-pointer transition-all ${
                          formData.emailRecipientType === 'CUSTOM'
                            ? 'bg-sky-500/10 border-sky-500/30 text-white'
                            : 'bg-slate-950 border-slate-800 text-slate-400 hover:text-slate-200'
                        }`}>
                          <input
                            type="radio"
                            name="emailRecipientType"
                            checked={formData.emailRecipientType === 'CUSTOM'}
                            onChange={() => setFormData({ ...formData, emailRecipientType: 'CUSTOM' })}
                            className="mt-0.5 text-sky-500 focus:ring-0"
                          />
                          <div>
                            <span className="font-semibold block text-slate-200">Custom email address</span>
                            <span className="text-[10px] text-slate-400">Route alerts for this schedule to a specific inbox</span>
                          </div>
                        </label>
                      </div>

                      {formData.emailRecipientType === 'CUSTOM' && (
                        <div className="space-y-1">
                          <input
                            type="email"
                            value={formData.customRecipientEmail}
                            onChange={(e) => setFormData({ ...formData, customRecipientEmail: e.target.value })}
                            placeholder="Custom recipient email (e.g. task-alerts@example.com)"
                            className="w-full px-3 py-2 bg-slate-950 border border-sky-500/50 rounded-xl text-white text-xs font-mono focus:outline-none focus:border-sky-400"
                          />
                          <p className="text-[10px] text-slate-400">
                            Must be a valid email address. If blank or invalid, notifications will fail without silent fallback.
                          </p>
                        </div>
                      )}
                    </div>
                  )}
                </div>

                {/* Template Mode Selection */}
                <div className="space-y-3">
                  <div className="flex items-center justify-between">
                    <span className="text-xs font-semibold text-slate-300">Message Content System</span>
                    <div className="flex items-center space-x-3 text-xs">
                      <label className="flex items-center space-x-1.5 cursor-pointer text-slate-300">
                        <input
                          type="radio"
                          name="templateMode"
                          checked={formData.templateMode === 'DEFAULT'}
                          onChange={() => setFormData({ ...formData, templateMode: 'DEFAULT' })}
                          className="text-sky-500 focus:ring-0"
                        />
                        <span>Default automatic message (Recommended)</span>
                      </label>
                      <label className="flex items-center space-x-1.5 cursor-pointer text-slate-300">
                        <input
                          type="radio"
                          name="templateMode"
                          checked={formData.templateMode === 'CUSTOM'}
                          onChange={() => setFormData({ ...formData, templateMode: 'CUSTOM' })}
                          className="text-sky-500 focus:ring-0"
                        />
                        <span>Custom message template</span>
                      </label>
                    </div>
                  </div>

                  {/* Custom Template Editor */}
                  {formData.templateMode === 'CUSTOM' && (
                    <div className="bg-slate-950 p-4 rounded-xl border border-slate-800 space-y-3">
                      {/* Event Tabs */}
                      <div className="flex items-center space-x-2 border-b border-slate-800 pb-2.5">
                        {[
                          { id: 'MISSED', label: 'Missed Task' },
                          { id: 'UPCOMING', label: 'Upcoming Reminder' },
                          { id: 'COMPLETED', label: 'Completed' },
                          { id: 'LATE', label: 'Late Completion' }
                        ].map((tab) => (
                          <button
                            key={tab.id}
                            type="button"
                            onClick={() => setFormData({ ...formData, activeTemplateTab: tab.id })}
                            className={`text-xs px-2.5 py-1 rounded-md font-semibold transition-colors ${
                              formData.activeTemplateTab === tab.id
                                ? 'bg-sky-500/20 text-sky-400 border border-sky-500/30'
                                : 'text-slate-400 hover:text-white'
                            }`}
                          >
                            {tab.label}
                          </button>
                        ))}
                      </div>

                      {/* Dynamic Placeholders Helper */}
                      <div>
                        <div className="flex items-center justify-between mb-1">
                          <span className="text-[11px] font-semibold text-slate-400">Click to insert dynamic placeholder:</span>
                        </div>
                        <div className="flex flex-wrap gap-1.5">
                          {SUPPORTED_PLACEHOLDERS.map((ph) => (
                            <button
                              key={ph}
                              type="button"
                              onClick={() => insertPlaceholder(ph)}
                              className="text-[10px] font-mono px-2 py-0.5 rounded bg-slate-900 hover:bg-slate-800 text-sky-300 border border-sky-500/30 transition-all"
                            >
                              + {ph}
                            </button>
                          ))}
                        </div>
                      </div>

                      {/* Template Textarea */}
                      <textarea
                        rows="3"
                        value={getActiveTemplateValue()}
                        onChange={(e) => setActiveTemplateValue(e.target.value)}
                        placeholder="Hi! You missed {taskName}, scheduled for {taskDate} between {startTime} and {endTime}. Please try to complete it in your next available session."
                        className="w-full px-3 py-2 bg-slate-900 border border-slate-700 rounded-xl text-white text-xs font-mono focus:outline-none focus:border-sky-500"
                      />

                      {/* Live Preview Box */}
                      <div className="bg-slate-900/90 border border-sky-500/20 rounded-xl p-3 space-y-1.5">
                        <div className="flex items-center space-x-1.5 text-[11px] font-bold text-sky-400">
                          <Sparkles className="w-3.5 h-3.5" />
                          <span>Live Message Preview ({formData.activeTemplateTab.replace('_', ' ')}):</span>
                        </div>
                        <p className="text-xs text-slate-200 leading-relaxed font-sans bg-slate-950 p-2.5 rounded-lg border border-slate-800">
                          {getLivePreview()}
                        </p>
                      </div>
                    </div>
                  )}

                  {formData.templateMode === 'DEFAULT' && (
                    <div className="bg-slate-950/60 p-3 rounded-xl border border-slate-800 text-xs text-slate-400 leading-relaxed flex items-start space-x-2">
                      <Info className="w-4 h-4 text-sky-400 flex-shrink-0 mt-0.5" />
                      <div>
                        <strong className="text-slate-200">Built-in smart templates active:</strong> Automatically generates rich multipart HTML & text emails with your task title, scheduled date, exact start/end times, category encouragement, and weekly progress.
                      </div>
                    </div>
                  )}
                </div>
              </div>

              {/* Section 2B: Smart Mobile & Browser Alarm Configuration */}
              <div className="pt-4 border-t border-slate-800 space-y-4">
                <div className="flex items-center justify-between">
                  <div className="flex items-center space-x-2">
                    <Volume2 className="w-4 h-4 text-amber-400" />
                    <h4 className="text-sm font-bold text-white uppercase tracking-wider">
                      Smart Activity Alarm
                    </h4>
                  </div>
                  <label className="flex items-center space-x-2 text-xs text-amber-400 cursor-pointer">
                    <input
                      type="checkbox"
                      checked={formData.alarmEnabled}
                      onChange={(e) => setFormData({ ...formData, alarmEnabled: e.target.checked })}
                      className="rounded bg-slate-900 border-slate-700 text-amber-500 focus:ring-0"
                    />
                    <span className="font-bold">Enable Alarm</span>
                  </label>
                </div>

                {formData.alarmEnabled && (
                  <div className="bg-slate-950/80 p-4 rounded-xl border border-amber-500/20 space-y-3">
                    <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                      <div>
                        <label className="block text-xs font-semibold text-slate-300 uppercase tracking-wider mb-1">
                          Trigger Timing
                        </label>
                        <select
                          value={formData.alarmMinutesBefore}
                          onChange={(e) => setFormData({ ...formData, alarmMinutesBefore: parseInt(e.target.value, 10) })}
                          className="w-full px-3 py-2 bg-slate-900 border border-slate-700 rounded-xl text-slate-100 text-xs focus:outline-none focus:border-amber-500"
                        >
                          <option value="0">At Activity Start Time ({formData.startTime || '09:00'})</option>
                          <option value="5">5 minutes before start</option>
                          <option value="10">10 minutes before start</option>
                          <option value="15">15 minutes before start</option>
                          <option value="30">30 minutes before start</option>
                        </select>
                      </div>

                      <div>
                        <label className="block text-xs font-semibold text-slate-300 uppercase tracking-wider mb-1">
                          Alarm Sound Tone
                        </label>
                        <div className="flex items-center space-x-2">
                          <select
                            value={formData.alarmSound}
                            onChange={(e) => setFormData({ ...formData, alarmSound: e.target.value })}
                            className="flex-1 px-3 py-2 bg-slate-900 border border-slate-700 rounded-xl text-slate-100 text-xs focus:outline-none focus:border-amber-500"
                          >
                            {AVAILABLE_ALARM_SOUNDS.map((s) => (
                              <option key={s.id} value={s.id}>{s.label}</option>
                            ))}
                          </select>
                          <button
                            type="button"
                            onClick={() => playSound(formData.alarmSound)}
                            className="px-3 py-2 bg-amber-500/20 hover:bg-amber-500/30 text-amber-300 text-xs font-bold rounded-xl border border-amber-500/30 transition-colors flex items-center space-x-1"
                            title="Preview synthesized alarm audio"
                          >
                            <Volume2 className="w-3.5 h-3.5" />
                            <span>Preview</span>
                          </button>
                        </div>
                      </div>
                    </div>
                    <p className="text-[11px] text-slate-400">
                      When the trigger time arrives, an audible alarm will ring in your browser with options to Stop or Snooze.
                    </p>
                  </div>
                )}
              </div>

              {/* Submit Buttons */}
              <div className="pt-4 border-t border-slate-800 flex items-center justify-end space-x-3">
                <button
                  type="button"
                  onClick={() => setModalOpen(false)}
                  className="px-4 py-2 text-xs font-semibold text-slate-400 hover:text-white"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={submitting}
                  className="px-5 py-2 bg-gradient-to-r from-sky-500 to-indigo-600 hover:from-sky-400 hover:to-indigo-500 text-white text-xs font-bold rounded-xl shadow-lg shadow-sky-500/20 transition-all disabled:opacity-50"
                >
                  {submitting ? 'Saving...' : editingActivity ? 'Update Schedule' : 'Create Schedule'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};

export default Schedules;
