import React, { useState, useEffect, useCallback, useRef } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import api from '../services/api';
import MonthlyCalendar from '../components/MonthlyCalendar';
import {
  getTodayKolkata,
  parseYmd,
  shiftMonth,
  getDaysInMonth,
  formatYmd,
  formatDisplayDate,
  formatMonthYear,
} from '../utils/dateUtils';
import {
  CheckCircle2,
  Clock,
  Calendar,
  MessageSquare,
  Check,
  Plus,
  Volume2,
  CalendarDays,
  ChevronLeft,
  ChevronRight,
  AlertCircle,
} from 'lucide-react';

export default function Activities() {
  const [searchParams, setSearchParams] = useSearchParams();
  const todayStr = getTodayKolkata();

  const initialDate = (() => {
    const param = searchParams.get('date');
    return param && /^\d{4}-\d{2}-\d{2}$/.test(param) ? param : todayStr;
  })();
  const initialYm = parseYmd(initialDate);

  const [selectedDate, setSelectedDate] = useState(initialDate);
  const [viewYear, setViewYear] = useState(initialYm.year);
  const [viewMonth, setViewMonth] = useState(initialYm.month);

  const [tasks, setTasks] = useState([]);
  const [monthlySummary, setMonthlySummary] = useState(null);
  const [loadingTasks, setLoadingTasks] = useState(true);
  const [activeNoteTaskId, setActiveNoteTaskId] = useState(null);
  const [noteText, setNoteText] = useState('');
  const [savingNote, setSavingNote] = useState(false);
  const activeMobileDateRef = useRef(null);

  const isFutureDate = selectedDate > todayStr;
  const isToday = selectedDate === todayStr;

  const fetchTasksForDate = useCallback(async (date) => {
    try {
      setLoadingTasks(true);
      const res = await api.get(`/tasks?date=${date}`);
      setTasks(res.data || []);
    } catch (err) {
      console.error('Failed to fetch activities for date', err);
    } finally {
      setLoadingTasks(false);
    }
  }, []);

  const fetchMonthOverview = useCallback(async (year, month) => {
    try {
      const res = await api.get(`/analytics/monthly?year=${year}&month=${month}`);
      setMonthlySummary(res.data);
    } catch (err) {
      console.error('Failed to fetch month activity indicators', err);
    }
  }, []);

  useEffect(() => {
    fetchTasksForDate(selectedDate);
  }, [selectedDate, fetchTasksForDate]);

  useEffect(() => {
    fetchMonthOverview(viewYear, viewMonth);
  }, [viewYear, viewMonth, fetchMonthOverview]);

  useEffect(() => {
    const raf = requestAnimationFrame(() => {
      if (activeMobileDateRef.current) {
        activeMobileDateRef.current.scrollIntoView({ inline: 'end', block: 'nearest', behavior: 'auto' });
      }
    });
    return () => cancelAnimationFrame(raf);
  }, [selectedDate, viewYear, viewMonth, monthlySummary]);

  const handleSelectDate = (dateStr) => {
    setSelectedDate(dateStr);
    setActiveNoteTaskId(null);
    const { year, month } = parseYmd(dateStr);
    if (year !== viewYear || month !== viewMonth) {
      setViewYear(year);
      setViewMonth(month);
    }
    setSearchParams({ date: dateStr }, { replace: true });
  };

  const handlePrevMonth = () => {
    const prev = shiftMonth(viewYear, viewMonth, -1);
    setViewYear(prev.year);
    setViewMonth(prev.month);
  };

  const handleNextMonth = () => {
    const next = shiftMonth(viewYear, viewMonth, 1);
    setViewYear(next.year);
    setViewMonth(next.month);
  };

  const handleJumpToday = () => {
    handleSelectDate(todayStr);
  };

  const handleStatusChange = async (taskId, newStatus) => {
    try {
      await api.patch(`/tasks/${taskId}/status?status=${newStatus}`);
      await Promise.all([
        fetchTasksForDate(selectedDate),
        fetchMonthOverview(viewYear, viewMonth),
      ]);
    } catch (err) {
      console.error('Failed to update task status', err);
    }
  };

  const handleSaveNotes = async (taskId) => {
    try {
      setSavingNote(true);
      await api.patch(`/tasks/${taskId}/notes`, { notes: noteText });
      setActiveNoteTaskId(null);
      fetchTasksForDate(selectedDate);
    } catch (err) {
      console.error('Failed to save note', err);
    } finally {
      setSavingNote(false);
    }
  };

  // Horizontal compact strip days for mobile/tablet
  const daysInMonth = getDaysInMonth(viewYear, viewMonth);
  const summaryMap = {};
  for (const s of monthlySummary?.dailySummaries || []) {
    summaryMap[s.date] = s;
  }
  const monthDays = Array.from({ length: daysInMonth }, (_, i) => i + 1);

  // Selected day counts
  const completedCount = tasks.filter((t) => t.status === 'COMPLETED' || t.status === 'LATE_COMPLETED').length;
  const missedCount = tasks.filter((t) => !isFutureDate && t.status === 'MISSED').length;
  const pendingCount = tasks.filter((t) => !isFutureDate && t.status === 'PENDING').length;

  const getVisualStatus = (task) => {
    if (task.status === 'COMPLETED') {
      return { label: 'Completed', cls: 'bg-success-soft text-success border-success-border' };
    }
    if (task.status === 'LATE_COMPLETED') {
      return { label: 'Late Completed', cls: 'bg-warning-soft text-warning border-warning-border' };
    }
    if (task.status === 'MISSED') {
      return { label: 'Missed', cls: 'bg-danger-soft text-danger border-danger-border' };
    }
    if (isFutureDate) {
      return { label: 'Upcoming', cls: 'bg-lavender-soft text-lavender border-lavender-border' };
    }
    return { label: 'Pending', cls: 'bg-accent-soft text-accent border-accent-border' };
  };

  return (
    <div className="lg-page">
      {/* Header */}
      <div className="lg-card p-5 flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div>
          <div className="flex items-center gap-1.5 text-xs font-semibold uppercase tracking-wider text-accent">
            <CalendarDays className="w-3.5 h-3.5" />
            <span>Daily Activities & Upcoming Planner • Asia/Kolkata</span>
          </div>
          <h1 className="text-2xl font-bold text-ink tracking-tight mt-0.5">
            Activities
          </h1>
          <p className="text-xs text-ink-muted mt-0.5">
            Pick any date from the selector to review, complete, or annotate scheduled routines.
          </p>
        </div>

        <div className="flex items-center gap-2 self-start sm:self-auto">
          {!isToday && (
            <button onClick={handleJumpToday} className="lg-btn-secondary">
              Today
            </button>
          )}
          <Link to="/schedules" className="lg-btn-primary">
            <Plus className="w-4 h-4" />
            <span>Manage Schedules</span>
          </Link>
        </div>
      </div>

      {/* Mobile / Tablet Compact Horizontal Date Selector */}
      <div className="lg:hidden lg-card p-4 space-y-3">
        <div className="flex items-center justify-between">
          <button
            type="button"
            onClick={handlePrevMonth}
            className="p-1.5 rounded-lg border border-borderSoft bg-surface hover:bg-subtle text-ink-secondary"
            aria-label="Previous month"
          >
            <ChevronLeft className="w-4 h-4" />
          </button>
          <span className="text-sm font-bold text-ink">{formatMonthYear(viewYear, viewMonth)}</span>
          <button
            type="button"
            onClick={handleNextMonth}
            className="p-1.5 rounded-lg border border-borderSoft bg-surface hover:bg-subtle text-ink-secondary"
            aria-label="Next month"
          >
            <ChevronRight className="w-4 h-4" />
          </button>
        </div>

        <div className="flex gap-2 overflow-x-auto pb-1">
          {monthDays.map((dayNum) => {
            const dStr = formatYmd(viewYear, viewMonth, dayNum);
            const sum = summaryMap[dStr];
            const selected = dStr === selectedDate;
            const today = dStr === todayStr;
            const wd = new Date(`${dStr}T00:00:00`).toLocaleDateString('en-US', { weekday: 'short' });
            const total = sum ? sum.total : 0;

            return (
              <button
                key={dStr}
                ref={selected ? activeMobileDateRef : null}
                type="button"
                onClick={() => handleSelectDate(dStr)}
                className={`min-w-[52px] py-2 px-1.5 rounded-xl border flex flex-col items-center gap-0.5 flex-shrink-0 transition-all ${
                  selected
                    ? 'bg-accent text-white border-accent shadow-sm'
                    : today
                      ? 'bg-accent-soft text-accent border-accent/50 font-semibold'
                      : 'bg-surface text-ink-secondary border-borderSoft hover:bg-subtle'
                }`}
              >
                <span className="text-[10px] uppercase">{wd.substring(0, 2)}</span>
                <span className="text-sm font-bold leading-tight">{dayNum}</span>
                {total > 0 && (
                  <span
                    className={`text-[9px] px-1.5 rounded-full font-semibold ${
                      selected ? 'bg-white/25 text-white' : 'bg-subtle text-ink-muted'
                    }`}
                  >
                    {total}
                  </span>
                )}
              </button>
            );
          })}
        </div>
      </div>

      {/* Desktop Balanced Two-Column Layout: 32% Left Day Selector | 68% Right Activities List */}
      <div className="grid grid-cols-1 lg:grid-cols-[minmax(300px,32%)_minmax(0,1fr)] gap-5 items-start">
        {/* Left Dedicated Day Selector Panel (Desktop Sticky) */}
        <aside className="hidden lg:flex lg:flex-col lg:sticky lg:top-20 gap-4 min-w-0">
          <div className="lg-card p-5">
            <MonthlyCalendar
              year={viewYear}
              month={viewMonth}
              selectedDate={selectedDate}
              dailySummaries={monthlySummary?.dailySummaries || []}
              onSelectDate={handleSelectDate}
              onPrevMonth={handlePrevMonth}
              onNextMonth={handleNextMonth}
              onJumpToday={handleJumpToday}
              compact={true}
            />
          </div>

          {/* Month Quick Summary */}
          <div className="lg-card p-4 space-y-2.5 text-xs">
            <div className="flex items-center justify-between font-semibold text-ink">
              <span>{formatMonthYear(viewYear, viewMonth)} Summary</span>
              <span className="text-accent">
                {monthlySummary?.eligibleScheduled > 0 ? `${monthlySummary.completionPercentage}%` : '—'}
              </span>
            </div>
            <div className="grid grid-cols-2 gap-2 text-[11px] text-ink-secondary">
              <div className="bg-subtle rounded-lg px-2.5 py-1.5 flex justify-between">
                <span>Done</span>
                <strong className="text-success">{monthlySummary?.totalCompletedCount ?? 0}</strong>
              </div>
              <div className="bg-subtle rounded-lg px-2.5 py-1.5 flex justify-between">
                <span>Pending</span>
                <strong className="text-warning">{monthlySummary?.pendingCount ?? 0}</strong>
              </div>
              <div className="bg-subtle rounded-lg px-2.5 py-1.5 flex justify-between">
                <span>Missed</span>
                <strong className="text-danger">{monthlySummary?.missedCount ?? 0}</strong>
              </div>
              <div className="bg-subtle rounded-lg px-2.5 py-1.5 flex justify-between">
                <span>Upcoming</span>
                <strong className="text-lavender">{monthlySummary?.upcomingCount ?? 0}</strong>
              </div>
            </div>
          </div>
        </aside>

        {/* Right Selected Day Activities List */}
        <section className="space-y-4 min-w-0">
          {/* Selected Day Summary Bar */}
          <div className="lg-card p-4 sm:p-5 flex flex-col sm:flex-row sm:items-center justify-between gap-3">
            <div className="flex items-center gap-3">
              <div
                className={`w-10 h-10 rounded-xl flex items-center justify-center border ${
                  isFutureDate
                    ? 'bg-lavender-soft border-lavender-border text-lavender'
                    : 'bg-accent-soft border-accent-border text-accent'
                }`}
              >
                <CheckCircle2 className="w-5 h-5" />
              </div>
              <div>
                <div className="flex items-center gap-2">
                  <h2 className="text-base font-bold text-ink">
                    {isToday ? "Today's Activities" : formatDisplayDate(selectedDate, { weekday: 'long', month: 'short', day: 'numeric' })}
                  </h2>
                  {isToday && (
                    <span className="text-[10px] font-bold px-2 py-0.5 rounded-full bg-accent-soft text-accent border border-accent-border">
                      Today
                    </span>
                  )}
                  {isFutureDate && (
                    <span className="text-[10px] font-bold px-2 py-0.5 rounded-full bg-lavender-soft text-lavender border border-lavender-border">
                      Upcoming
                    </span>
                  )}
                </div>
                <p className="text-xs text-ink-muted mt-0.5">
                  {tasks.length} {tasks.length === 1 ? 'activity' : 'activities'}
                  {!isFutureDate && tasks.length > 0 && (
                    <> • {completedCount} completed • {pendingCount} pending • {missedCount} missed</>
                  )}
                </p>
              </div>
            </div>

            {!isFutureDate && tasks.length > 0 && (
              <div className="text-right">
                <span className="text-lg font-extrabold text-ink">
                  {Math.round((completedCount / tasks.length) * 100)}%
                </span>
                <span className="block text-[10px] uppercase tracking-wide text-ink-muted font-semibold">
                  Day Rate
                </span>
              </div>
            )}
          </div>

          {/* Activity Cards (Natural Flow — No Nested Scrollbar) */}
          {loadingTasks ? (
            <div className="lg-card p-12 text-center text-ink-muted">
              <div className="w-8 h-8 border-accent border-t-transparent rounded-full animate-spin mx-auto mb-3" style={{ borderWidth: '3px' }} />
              <p className="text-xs">Loading activities for {selectedDate}...</p>
            </div>
          ) : tasks.length === 0 ? (
            <div className="lg-card p-10 text-center space-y-3 border-dashed">
              <Calendar className="w-10 h-10 text-ink-faint mx-auto" />
              <h3 className="text-sm font-bold text-ink">No activities scheduled for this date</h3>
              <p className="text-xs text-ink-muted max-w-sm mx-auto">
                Select another date on the calendar or add a schedule to populate your daily list.
              </p>
              <Link to="/schedules" className="lg-btn-primary mt-1">
                <Plus className="w-4 h-4" />
                <span>Create Schedule</span>
              </Link>
            </div>
          ) : (
            <div className="space-y-3">
              {tasks.map((task) => {
                const isCompleted = task.status === 'COMPLETED' || task.status === 'LATE_COMPLETED';
                const isMissed = task.status === 'MISSED';
                const statusBadge = getVisualStatus(task);

                return (
                  <article
                    key={task.id}
                    className={`lg-card p-4 transition-all ${
                      isCompleted
                        ? 'bg-success-soft/35 border-success-border'
                        : isMissed
                          ? 'bg-danger-soft/35 border-danger-border'
                          : 'hover:shadow-cardHover'
                    }`}
                  >
                    <div className="flex items-start gap-3">
                      {/* Completion Checkbox */}
                      <button
                        type="button"
                        disabled={isFutureDate}
                        onClick={() => handleStatusChange(task.id, isCompleted ? 'PENDING' : 'COMPLETED')}
                        title={
                          isFutureDate
                            ? 'Upcoming activity — cannot complete ahead of schedule'
                            : isCompleted
                              ? 'Mark as pending'
                              : 'Mark as completed'
                        }
                        className={`mt-0.5 w-6 h-6 rounded-lg flex items-center justify-center flex-shrink-0 transition-all ${
                          isFutureDate
                            ? 'border-2 border-dashed border-lavender-border bg-lavender-soft/50 cursor-not-allowed text-transparent'
                            : isCompleted
                              ? 'bg-success text-white shadow-sm'
                              : isMissed
                                ? 'border-2 border-danger/60 hover:bg-danger-soft text-transparent hover:text-danger'
                                : 'border-2 border-slate-300 hover:border-accent text-transparent hover:text-accent'
                        }`}
                      >
                        <Check className="w-3.5 h-3.5 stroke-[3]" />
                      </button>

                      {/* Core Content */}
                      <div className="flex-1 min-w-0 space-y-1.5">
                        <div className="flex flex-wrap items-center gap-2">
                          <h3
                            className={`text-sm font-bold ${
                              isCompleted ? 'line-through text-ink-muted' : 'text-ink'
                            }`}
                          >
                            {task.title}
                          </h3>
                          <span className={`text-[10px] font-bold px-2 py-0.5 rounded-full border ${statusBadge.cls}`}>
                            {statusBadge.label}
                          </span>
                          {task.category && (
                            <span className="text-[10px] font-semibold px-2 py-0.5 rounded-full bg-subtle text-ink-secondary border border-borderSoft">
                              {task.category}
                            </span>
                          )}
                          {task.priority && (
                            <span
                              className={`text-[10px] font-bold px-2 py-0.5 rounded-full border ${
                                task.priority === 'HIGH'
                                  ? 'bg-danger-soft text-danger border-danger-border'
                                  : task.priority === 'MEDIUM'
                                    ? 'bg-warning-soft text-warning border-warning-border'
                                    : 'bg-subtle text-ink-muted border-borderSoft'
                              }`}
                            >
                              {task.priority}
                            </span>
                          )}
                        </div>

                        {task.description && (
                          <p className="text-xs text-ink-secondary leading-relaxed">
                            {task.description}
                          </p>
                        )}

                        <div className="flex flex-wrap items-center gap-3 text-xs text-ink-muted">
                          <span className="inline-flex items-center gap-1 font-mono text-accent font-medium">
                            <Clock className="w-3.5 h-3.5" />
                            {task.scheduledStartTime?.substring(0, 5)} – {task.scheduledEndTime?.substring(0, 5)}
                          </span>

                          {task.alarmEnabled && (
                            <span className="inline-flex items-center gap-1 text-[11px] font-semibold text-warning bg-warning-soft border border-warning-border px-2 py-0.5 rounded-full">
                              <Volume2 className="w-3 h-3" />
                              Alarm {task.alarmMinutesBefore > 0 ? `(${task.alarmMinutesBefore}m prior)` : 'on'}
                            </span>
                          )}

                          {task.completedAt && (
                            <span className="text-[11px] text-success font-medium">
                              Done at {new Date(task.completedAt).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
                            </span>
                          )}
                        </div>

                        {task.notes && (
                          <div className="mt-1.5 text-xs text-ink-secondary bg-subtle p-2.5 rounded-xl border border-borderSoft">
                            <span className="font-semibold text-ink">Note: </span>
                            {task.notes}
                          </div>
                        )}
                      </div>

                      {/* Right Action Controls (fixed position regardless of title length) */}
                      <div className="flex items-center gap-1.5 flex-shrink-0 self-start">
                        {isMissed && !isFutureDate && (
                          <button
                            type="button"
                            onClick={() => handleStatusChange(task.id, 'COMPLETED')}
                            className="h-8 px-2.5 inline-flex items-center justify-center text-[11px] font-semibold bg-warning-soft hover:bg-warning-border/50 text-warning border border-warning-border rounded-lg transition-colors whitespace-nowrap"
                          >
                            Complete Late
                          </button>
                        )}
                        <button
                          type="button"
                          onClick={() => {
                            setActiveNoteTaskId(activeNoteTaskId === task.id ? null : task.id);
                            setNoteText(task.notes || '');
                          }}
                          title="Add or edit note"
                          aria-label="Add or edit note"
                          className="w-8 h-8 inline-flex items-center justify-center text-ink-muted hover:text-accent hover:bg-accent-soft rounded-lg transition-colors flex-shrink-0"
                        >
                          <MessageSquare className="w-4 h-4" />
                        </button>
                      </div>
                    </div>

                    {activeNoteTaskId === task.id && (
                      <div className="mt-3 pt-3 border-t border-borderSoft flex flex-col sm:flex-row items-stretch sm:items-center gap-2">
                        <input
                          type="text"
                          value={noteText}
                          onChange={(e) => setNoteText(e.target.value)}
                          placeholder="Add a reflection or execution note..."
                          className="lg-input py-1.5 text-xs flex-1"
                        />
                        <div className="flex gap-2">
                          <button
                            type="button"
                            onClick={() => handleSaveNotes(task.id)}
                            disabled={savingNote}
                            className="lg-btn-primary py-1.5"
                          >
                            {savingNote ? 'Saving...' : 'Save Note'}
                          </button>
                          <button
                            type="button"
                            onClick={() => setActiveNoteTaskId(null)}
                            className="lg-btn-secondary py-1.5"
                          >
                            Cancel
                          </button>
                        </div>
                      </div>
                    )}
                  </article>
                );
              })}
            </div>
          )}

          {isFutureDate && tasks.length > 0 && (
            <div className="flex items-start gap-2 p-3 rounded-xl bg-lavender-soft/60 border border-lavender-border text-xs text-ink-secondary">
              <AlertCircle className="w-4 h-4 text-lavender flex-shrink-0 mt-0.5" />
              <span>
                These activities are scheduled for a future date. They appear as <strong>Upcoming</strong> and are not counted as missed or included in completion percentages until that day arrives.
              </span>
            </div>
          )}
        </section>
      </div>
    </div>
  );
}
