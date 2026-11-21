import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import api from '../services/api';
import { 
  CheckCircle2, 
  Clock, 
  AlertTriangle, 
  XCircle, 
  Calendar, 
  ChevronLeft, 
  ChevronRight, 
  MessageSquare,
  Sparkles,
  Check,
  Plus,
  ArrowRight,
  Volume2,
  CalendarDays,
  Layers
} from 'lucide-react';

export default function Activities() {
  const [selectedDate, setSelectedDate] = useState(() => {
    return new Date().toLocaleDateString('en-CA', { timeZone: 'Asia/Kolkata' });
  });

  const [todayTasks, setTodayTasks] = useState([]);
  const [upcomingTasks, setUpcomingTasks] = useState([]);
  const [loadingToday, setLoadingToday] = useState(true);
  const [loadingUpcoming, setLoadingUpcoming] = useState(true);
  const [activeNoteTaskId, setActiveNoteTaskId] = useState(null);
  const [noteText, setNoteText] = useState('');
  const [savingNote, setSavingNote] = useState(false);

  const fetchTodayTasks = async (date) => {
    try {
      setLoadingToday(true);
      const res = await api.get(`/tasks?date=${date}`);
      setTodayTasks(res.data);
    } catch (err) {
      console.error('Failed to fetch activities for date', err);
    } finally {
      setLoadingToday(false);
    }
  };

  const fetchUpcomingTasks = async () => {
    try {
      setLoadingUpcoming(true);
      const res = await api.get('/tasks/upcoming?days=7');
      setUpcomingTasks(res.data);
    } catch (err) {
      console.error('Failed to fetch upcoming tasks', err);
    } finally {
      setLoadingUpcoming(false);
    }
  };

  useEffect(() => {
    fetchTodayTasks(selectedDate);
  }, [selectedDate]);

  useEffect(() => {
    fetchUpcomingTasks();
  }, []);

  const handleStatusChange = async (taskId, newStatus) => {
    try {
      await api.patch(`/tasks/${taskId}/status?status=${newStatus}`);
      fetchTodayTasks(selectedDate);
    } catch (err) {
      console.error('Failed to update task status', err);
    }
  };

  const handleSaveNotes = async (taskId) => {
    try {
      setSavingNote(true);
      await api.patch(`/tasks/${taskId}/notes`, { notes: noteText });
      setActiveNoteTaskId(null);
      fetchTodayTasks(selectedDate);
    } catch (err) {
      console.error('Failed to save notes', err);
    } finally {
      setSavingNote(false);
    }
  };

  const changeDateByDays = (days) => {
    const current = new Date(selectedDate);
    current.setDate(current.getDate() + days);
    setSelectedDate(current.toLocaleDateString('en-CA'));
  };

  const isToday = () => {
    const today = new Date().toLocaleDateString('en-CA', { timeZone: 'Asia/Kolkata' });
    return selectedDate === today;
  };

  // Group upcoming tasks by date
  const groupedUpcoming = upcomingTasks.reduce((groups, task) => {
    const d = task.occurrenceDate;
    if (!groups[d]) groups[d] = [];
    groups[d].push(task);
    return groups;
  }, {});

  const sortedUpcomingDates = Object.keys(groupedUpcoming).sort();

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {/* Header */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4 bg-slate-800/80 backdrop-blur-md p-5 rounded-2xl border border-slate-700/60 shadow-xl">
        <div>
          <div className="flex items-center space-x-2 text-xs font-semibold uppercase tracking-wider text-sky-400">
            <CalendarDays className="w-3.5 h-3.5" />
            <span>Execution Center • Asia/Kolkata</span>
          </div>
          <h1 className="text-2xl sm:text-3xl font-extrabold text-white mt-1">
            Activities & Routine Execution
          </h1>
          <p className="text-slate-400 text-xs sm:text-sm mt-1">
            Track daily schedule occurrences, mark completions, and monitor upcoming days.
          </p>
        </div>

        <div className="flex items-center space-x-3">
          <Link
            to="/schedules"
            className="flex items-center space-x-2 px-4 py-2.5 bg-slate-900 hover:bg-slate-800 text-slate-200 border border-slate-700 text-xs font-bold rounded-xl transition-all shadow"
          >
            <Plus className="w-4 h-4 text-sky-400" />
            <span>Manage Schedules</span>
          </Link>
        </div>
      </div>

      {/* Main Grid: Section A (Today's Activities) & Section B (Upcoming Activities) */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-8">
        {/* Section A: Today's Activities Checklist (8 Cols on Desktop) */}
        <div className="lg:col-span-7 space-y-4">
          <div className="bg-slate-800/90 border border-slate-700/60 rounded-2xl p-5 shadow-xl space-y-4">
            <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3 pb-3 border-b border-slate-700/60">
              <div className="flex items-center space-x-2">
                <CheckCircle2 className="w-5 h-5 text-emerald-400" />
                <h2 className="text-base font-bold text-white">
                  {isToday() ? "Today's Activities" : `Activities for ${selectedDate}`}
                </h2>
                <span className="text-xs bg-slate-900 text-sky-400 font-bold px-2.5 py-0.5 rounded-full border border-slate-700">
                  {todayTasks.length}
                </span>
              </div>

              {/* Date Navigation Stepper */}
              <div className="flex items-center space-x-1.5 self-start sm:self-auto">
                <div className="flex items-center bg-slate-950 rounded-xl border border-slate-800 p-1">
                  <button
                    onClick={() => changeDateByDays(-1)}
                    className="p-1.5 text-slate-400 hover:text-white hover:bg-slate-850 rounded-lg transition-colors"
                    title="Previous day"
                  >
                    <ChevronLeft className="w-3.5 h-3.5" />
                  </button>
                  <input
                    type="date"
                    value={selectedDate}
                    onChange={(e) => setSelectedDate(e.target.value)}
                    className="bg-transparent text-slate-200 text-xs font-medium px-2 py-0.5 focus:outline-none"
                  />
                  <button
                    onClick={() => changeDateByDays(1)}
                    className="p-1.5 text-slate-400 hover:text-white hover:bg-slate-850 rounded-lg transition-colors"
                    title="Next day"
                  >
                    <ChevronRight className="w-3.5 h-3.5" />
                  </button>
                </div>
                {!isToday() && (
                  <button
                    onClick={() => setSelectedDate(new Date().toLocaleDateString('en-CA', { timeZone: 'Asia/Kolkata' }))}
                    className="px-2.5 py-1 text-[11px] font-semibold bg-sky-500/15 hover:bg-sky-500/25 text-sky-300 rounded-xl border border-sky-500/30 transition-colors"
                  >
                    Today
                  </button>
                )}
              </div>
            </div>

            {loadingToday ? (
              <div className="py-16 text-center text-slate-400">
                <div className="w-8 h-8 border-4 border-sky-500 border-t-transparent rounded-full animate-spin mx-auto mb-3" />
                <p className="text-xs">Loading activity schedule...</p>
              </div>
            ) : todayTasks.length === 0 ? (
              <div className="py-12 px-4 text-center space-y-3 bg-slate-950/40 rounded-xl border border-dashed border-slate-800">
                <Calendar className="w-10 h-10 text-slate-600 mx-auto" />
                <h3 className="text-sm font-semibold text-slate-300">No activities scheduled for this date</h3>
                <p className="text-xs text-slate-500 max-w-sm mx-auto">
                  Configure fixed weekly routines or customizable schedules to populate your daily checklist.
                </p>
                <Link
                  to="/schedules"
                  className="mt-2 inline-flex items-center space-x-2 px-3.5 py-1.5 bg-sky-500 hover:bg-sky-400 text-white text-xs font-bold rounded-xl transition-colors"
                >
                  <Plus className="w-3.5 h-3.5" />
                  <span>Create Schedule</span>
                </Link>
              </div>
            ) : (
              <div className="space-y-3">
                {todayTasks.map((task) => {
                  const isCompleted = task.status === 'COMPLETED' || task.status === 'LATE_COMPLETED';
                  const isMissed = task.status === 'MISSED';
                  const isLateCompleted = task.status === 'LATE_COMPLETED';

                  return (
                    <div
                      key={task.id}
                      className={`p-4 rounded-2xl border transition-all ${
                        isCompleted
                          ? 'bg-emerald-950/15 border-emerald-500/30'
                          : isMissed
                          ? 'bg-rose-950/15 border-rose-500/30'
                          : 'bg-slate-900/60 border-slate-700/60 hover:border-slate-600'
                      }`}
                    >
                      <div className="flex items-start justify-between gap-3">
                        {/* Complete / Toggle Checkbox button */}
                        <button
                          onClick={() => handleStatusChange(task.id, isCompleted ? 'PENDING' : 'COMPLETED')}
                          className={`mt-1 w-7 h-7 rounded-lg flex items-center justify-center transition-all flex-shrink-0 ${
                            isCompleted
                              ? 'bg-emerald-500 text-slate-950 shadow-md shadow-emerald-500/20'
                              : isMissed
                              ? 'border-2 border-rose-500/50 hover:border-rose-400 text-transparent hover:text-rose-400'
                              : 'border-2 border-slate-600 hover:border-sky-400 text-transparent hover:text-sky-400'
                          }`}
                          title={isCompleted ? 'Click to mark pending' : 'Click to complete'}
                        >
                          <Check className="w-4 h-4 stroke-[3]" />
                        </button>

                        {/* Activity Details */}
                        <div className="flex-1 min-w-0">
                          <div className="flex flex-wrap items-center gap-2 mb-1">
                            <h4 className={`text-sm font-bold ${isCompleted ? 'line-through text-slate-400' : 'text-white'}`}>
                              {task.title}
                            </h4>

                            {task.category && (
                              <span className="text-[10px] uppercase font-bold tracking-wider px-2 py-0.5 rounded-md bg-slate-800 text-slate-300 border border-slate-700">
                                {task.category}
                              </span>
                            )}

                            <span className={`text-[10px] uppercase font-bold tracking-wider px-2 py-0.5 rounded-md border ${
                              task.priority === 'HIGH'
                                ? 'bg-rose-500/10 text-rose-400 border-rose-500/30'
                                : task.priority === 'MEDIUM'
                                ? 'bg-amber-500/10 text-amber-400 border-amber-500/30'
                                : 'bg-slate-800 text-slate-400 border-slate-700'
                            }`}>
                              {task.priority}
                            </span>

                            {isLateCompleted && (
                              <span className="text-[10px] font-bold px-2 py-0.5 rounded-md bg-amber-500/15 text-amber-300 border border-amber-500/30">
                                Completed Late
                              </span>
                            )}
                            {isMissed && (
                              <span className="text-[10px] font-bold px-2 py-0.5 rounded-md bg-rose-500/15 text-rose-300 border border-rose-500/30">
                                Missed
                              </span>
                            )}
                            {task.alarmEnabled && (
                              <span className="text-[10px] font-bold px-2 py-0.5 rounded-md bg-amber-500/10 text-amber-400 border border-amber-500/20 flex items-center space-x-1">
                                <Volume2 className="w-3 h-3" />
                                <span>Alarm</span>
                              </span>
                            )}
                          </div>

                          {task.description && (
                            <p className="text-xs text-slate-400 mb-2 line-clamp-2">{task.description}</p>
                          )}

                          <div className="flex flex-wrap items-center gap-4 text-xs text-slate-400">
                            <div className="flex items-center space-x-1 font-mono text-sky-400">
                              <Clock className="w-3.5 h-3.5" />
                              <span>{task.scheduledStartTime?.substring(0, 5)} - {task.scheduledEndTime?.substring(0, 5)}</span>
                            </div>

                            {task.completedAt && (
                              <span className="text-emerald-400 text-[11px]">
                                Completed: {new Date(task.completedAt).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
                              </span>
                            )}
                          </div>

                          {task.notes && (
                            <div className="mt-2 text-xs text-slate-300 bg-slate-950/70 p-2.5 rounded-xl border border-slate-800">
                              <span className="font-semibold text-slate-400">Note: </span>
                              {task.notes}
                            </div>
                          )}
                        </div>

                        {/* Actions */}
                        <div className="flex flex-col items-end space-y-2 flex-shrink-0">
                          {isMissed && (
                            <button
                              onClick={() => handleStatusChange(task.id, 'COMPLETED')}
                              className="px-2 py-1 text-xs font-semibold bg-amber-500/20 text-amber-300 hover:bg-amber-500/30 rounded-lg border border-amber-500/30 transition-colors"
                            >
                              Complete Late
                            </button>
                          )}

                          <button
                            onClick={() => {
                              setActiveNoteTaskId(activeNoteTaskId === task.id ? null : task.id);
                              setNoteText(task.notes || '');
                            }}
                            className="p-1.5 text-slate-400 hover:text-sky-400 rounded-lg transition-colors"
                            title="Reflection Note"
                          >
                            <MessageSquare className="w-4 h-4" />
                          </button>
                        </div>
                      </div>

                      {/* Inline Note Editor */}
                      {activeNoteTaskId === task.id && (
                        <div className="mt-3 pt-3 border-t border-slate-800 flex items-center gap-2">
                          <input
                            type="text"
                            value={noteText}
                            onChange={(e) => setNoteText(e.target.value)}
                            placeholder="Add execution reflection or progress note..."
                            className="flex-1 bg-slate-950 border border-slate-700 rounded-lg px-3 py-1.5 text-xs text-slate-200 focus:outline-none focus:border-sky-500"
                          />
                          <button
                            onClick={() => handleSaveNotes(task.id)}
                            disabled={savingNote}
                            className="px-3 py-1.5 bg-sky-500 hover:bg-sky-400 text-white text-xs font-semibold rounded-lg transition-colors disabled:opacity-50"
                          >
                            Save
                          </button>
                          <button
                            onClick={() => setActiveNoteTaskId(null)}
                            className="px-2 py-1.5 text-slate-400 hover:text-white text-xs"
                          >
                            Cancel
                          </button>
                        </div>
                      )}
                    </div>
                  );
                })}
              </div>
            )}
          </div>
        </div>

        {/* Section B: Upcoming Activities (5 Cols on Desktop) */}
        <div className="lg:col-span-5 space-y-4">
          <div className="bg-slate-800/90 border border-slate-700/60 rounded-2xl p-5 shadow-xl space-y-4">
            <div className="flex items-center justify-between pb-3 border-b border-slate-700/60">
              <div className="flex items-center space-x-2">
                <Clock className="w-5 h-5 text-sky-400" />
                <h3 className="text-base font-bold text-white">Upcoming Activities</h3>
              </div>
              <span className="text-xs text-slate-400 font-mono">Next 7 Days</span>
            </div>

            {loadingUpcoming ? (
              <div className="py-16 text-center text-slate-400">
                <div className="w-7 h-7 border-4 border-sky-500 border-t-transparent rounded-full animate-spin mx-auto mb-2" />
                <p className="text-xs">Loading upcoming schedule occurrences...</p>
              </div>
            ) : sortedUpcomingDates.length === 0 ? (
              <div className="py-10 px-4 text-center space-y-2 bg-slate-950/40 rounded-xl border border-dashed border-slate-800">
                <Layers className="w-8 h-8 text-slate-600 mx-auto" />
                <h4 className="text-xs font-semibold text-slate-300">No upcoming tasks scheduled</h4>
                <p className="text-[11px] text-slate-500">
                  Routines scheduled for future days will appear grouped here automatically.
                </p>
              </div>
            ) : (
              <div className="space-y-4 max-h-[750px] overflow-y-auto pr-1">
                {sortedUpcomingDates.map((dateStr) => {
                  const tasksForDate = groupedUpcoming[dateStr];
                  const formattedHeader = new Date(dateStr + 'T00:00:00').toLocaleDateString('en-US', {
                    weekday: 'long',
                    month: 'short',
                    day: 'numeric'
                  });

                  return (
                    <div key={dateStr} className="space-y-2">
                      <div className="flex items-center space-x-2 text-xs font-bold text-sky-400 uppercase tracking-wider bg-slate-900/90 px-3 py-1.5 rounded-xl border border-slate-800">
                        <Calendar className="w-3.5 h-3.5" />
                        <span>{formattedHeader}</span>
                        <span className="text-[10px] text-slate-500 lowercase font-mono">
                          ({tasksForDate.length} {tasksForDate.length === 1 ? 'task' : 'tasks'})
                        </span>
                      </div>

                      <div className="space-y-2 pl-2">
                        {tasksForDate.map((task) => (
                          <div
                            key={task.id}
                            className="p-3 rounded-xl bg-slate-950/80 border border-slate-800/80 hover:border-slate-700 flex items-center justify-between transition-all"
                          >
                            <div className="space-y-0.5 min-w-0 pr-2">
                              <h5 className="text-xs font-bold text-slate-200 truncate">{task.title}</h5>
                              <div className="flex items-center space-x-2 text-[11px] text-slate-400 font-mono">
                                <span className="text-sky-400">
                                  {task.scheduledStartTime?.substring(0, 5)} - {task.scheduledEndTime?.substring(0, 5)}
                                </span>
                                {task.category && (
                                  <span className="text-slate-500">• {task.category}</span>
                                )}
                              </div>
                            </div>

                            <div className="flex items-center space-x-2 flex-shrink-0">
                              {task.alarmEnabled && (
                                <span className="text-[10px] text-amber-400 bg-amber-500/10 px-1.5 py-0.5 rounded border border-amber-500/20" title="Alarm Enabled">
                                  <Volume2 className="w-3 h-3" />
                                </span>
                              )}
                              <span className="text-[10px] font-semibold text-amber-400 bg-amber-500/10 px-2 py-0.5 rounded border border-amber-500/20">
                                Scheduled
                              </span>
                            </div>
                          </div>
                        ))}
                      </div>
                    </div>
                  );
                })}
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
