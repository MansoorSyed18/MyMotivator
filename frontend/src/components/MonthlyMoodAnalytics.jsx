import React, { useState, useEffect } from 'react';
import api from '../services/api';
import {
  ResponsiveContainer,
  LineChart,
  Line,
  XAxis,
  YAxis,
  Tooltip,
  CartesianGrid,
} from 'recharts';
import {
  Smile,
  Zap,
  Calendar,
  ChevronLeft,
  ChevronRight,
  Sparkles,
  TrendingUp,
  Heart,
  MessageSquare,
  History,
  X,
} from 'lucide-react';
import { MONTH_NAMES, getCurrentYearMonthKolkata } from '../utils/dateUtils';

export default function MonthlyMoodAnalytics() {
  const { year: currentActualYear, month: currentActualMonth } = getCurrentYearMonthKolkata();
  const [currentYear, setCurrentYear] = useState(currentActualYear);
  const [currentMonth, setCurrentMonth] = useState(currentActualMonth);
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [showMonthPicker, setShowMonthPicker] = useState(false);

  const isCurrentMonth = currentYear === currentActualYear && currentMonth === currentActualMonth;
  const isFutureMonth = (y, m) => y > currentActualYear || (y === currentActualYear && m > currentActualMonth);

  useEffect(() => {
    const fetchMonthly = async () => {
      try {
        setLoading(true);
        const res = await api.get(`/mood/monthly?year=${currentYear}&month=${currentMonth}`);
        setData(res.data);
      } catch (err) {
        console.error('Failed to load monthly mood analytics', err);
      } finally {
        setLoading(false);
      }
    };
    fetchMonthly();
  }, [currentYear, currentMonth]);

  const changeMonth = (offset) => {
    let m = currentMonth + offset;
    let y = currentYear;
    if (m > 12) { m = 1; y += 1; }
    if (m < 1) { m = 12; y -= 1; }
    if (isFutureMonth(y, m)) return;
    setCurrentYear(y);
    setCurrentMonth(m);
  };

  const monthName = `${MONTH_NAMES[currentMonth - 1]} ${currentYear}`;
  const daysInMonth = data?.daysInMonth || 30;
  const logsMap = {};
  (data?.dailyLogs || []).forEach((log) => {
    logsMap[parseInt(log.date.split('-')[2], 10)] = log;
  });

  const chartData = Array.from({ length: daysInMonth }, (_, i) => {
    const d = i + 1;
    const log = logsMap[d];
    return {
      day: d,
      date: `${currentYear}-${String(currentMonth).padStart(2, '0')}-${String(d).padStart(2, '0')}`,
      mood: log ? log.moodScore : null,
      energy: log ? log.energyScore : null,
      notes: log ? log.notes : null,
    };
  });

  const CustomTooltip = ({ active, payload, label }) => {
    if (!active || !payload?.length) return null;
    const item = payload[0].payload;
    return (
      <div className="bg-surface border border-borderSoft p-3 rounded-xl shadow-cardHover text-xs space-y-1">
        <p className="font-bold text-ink">Day {label} ({item.date})</p>
        {item.mood !== null ? (
          <>
            <p className="text-warning font-semibold">Mood: {item.mood} / 10</p>
            <p className="text-accent font-semibold">Energy: {item.energy} / 10</p>
            {item.notes && <p className="text-ink-muted italic max-w-xs pt-1 border-t border-borderSoft">"{item.notes}"</p>}
          </>
        ) : (
          <p className="text-ink-faint italic">No check-in</p>
        )}
      </div>
    );
  };

  const availableYears = [currentActualYear, currentActualYear - 1, currentActualYear - 2];

  return (
    <div className="lg-card p-5 sm:p-6 space-y-5">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 pb-4 border-b border-borderSoft">
        <div>
          <div className="flex items-center gap-1.5 text-xs font-semibold uppercase tracking-wider text-lavender">
            <Heart className="w-3.5 h-3.5" />
            <span>Optional Wellbeing Dimension</span>
          </div>
          <h2 className="text-lg font-bold text-ink mt-0.5">Monthly Mood & Energy Trends</h2>
          <p className="text-xs text-ink-muted">Tracked independently from activity completion percentages.</p>
        </div>

        <div className="flex flex-wrap items-center gap-2">
          <button
            type="button"
            onClick={() => setShowMonthPicker(!showMonthPicker)}
            className={showMonthPicker ? 'lg-btn-primary' : 'lg-btn-secondary'}
          >
            <History className="w-3.5 h-3.5" />
            <span>View Past Months</span>
          </button>

          {!isCurrentMonth && (
            <button
              type="button"
              onClick={() => { setCurrentYear(currentActualYear); setCurrentMonth(currentActualMonth); }}
              className="px-3 py-2 rounded-xl text-xs font-semibold bg-success-soft text-success border border-success-border"
            >
              Current Month
            </button>
          )}

          <div className="flex items-center bg-surface rounded-xl border border-borderSoft p-1">
            <button type="button" onClick={() => changeMonth(-1)} className="p-1.5 text-ink-secondary hover:text-ink hover:bg-subtle rounded-lg">
              <ChevronLeft className="w-4 h-4" />
            </button>
            <span className="text-xs font-semibold text-ink px-2.5 min-w-[120px] text-center">{monthName}</span>
            <button
              type="button"
              onClick={() => changeMonth(1)}
              disabled={isCurrentMonth}
              className={`p-1.5 rounded-lg ${isCurrentMonth ? 'text-ink-faint cursor-not-allowed' : 'text-ink-secondary hover:text-ink hover:bg-subtle'}`}
            >
              <ChevronRight className="w-4 h-4" />
            </button>
          </div>
        </div>
      </div>

      {showMonthPicker && (
        <div className="bg-subtle/70 border border-borderSoft rounded-2xl p-4 space-y-3">
          <div className="flex items-center justify-between">
            <span className="text-xs font-bold text-ink inline-flex items-center gap-1.5">
              <Calendar className="w-3.5 h-3.5 text-accent" />
              Select Month & Year
            </span>
            <button type="button" onClick={() => setShowMonthPicker(false)} className="p-1 text-ink-muted hover:text-ink">
              <X className="w-4 h-4" />
            </button>
          </div>
          {availableYears.map((yr) => (
            <div key={yr} className="space-y-1.5">
              <div className="text-[11px] font-bold text-ink-muted">{yr}</div>
              <div className="grid grid-cols-4 sm:grid-cols-6 gap-1.5">
                {MONTH_NAMES.map((name, idx) => {
                  const mNum = idx + 1;
                  const disabled = isFutureMonth(yr, mNum);
                  const selected = yr === currentYear && mNum === currentMonth;
                  return (
                    <button
                      key={name}
                      type="button"
                      disabled={disabled}
                      onClick={() => { setCurrentYear(yr); setCurrentMonth(mNum); setShowMonthPicker(false); }}
                      className={`py-1.5 text-xs font-semibold rounded-lg border transition-colors ${
                        selected
                          ? 'bg-accent text-white border-accent'
                          : disabled
                            ? 'bg-surface/40 text-ink-faint border-borderSoft/50 cursor-not-allowed'
                            : 'bg-surface text-ink-secondary border-borderSoft hover:bg-accent-soft hover:text-accent'
                      }`}
                    >
                      {name.substring(0, 3)}
                    </button>
                  );
                })}
              </div>
            </div>
          ))}
        </div>
      )}

      <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
        <div className="p-4 rounded-xl bg-subtle/60 border border-borderSoft flex items-center justify-between">
          <div>
            <p className="text-[11px] font-semibold text-warning uppercase tracking-wide">Average Mood</p>
            <p className="text-2xl font-extrabold text-ink mt-1">
              {data ? data.averageMood : 0} <span className="text-xs font-normal text-ink-muted">/ 10</span>
            </p>
          </div>
          <div className="w-10 h-10 rounded-xl bg-warning-soft text-warning flex items-center justify-center">
            <Smile className="w-5 h-5" />
          </div>
        </div>

        <div className="p-4 rounded-xl bg-subtle/60 border border-borderSoft flex items-center justify-between">
          <div>
            <p className="text-[11px] font-semibold text-accent uppercase tracking-wide">Average Energy</p>
            <p className="text-2xl font-extrabold text-ink mt-1">
              {data ? data.averageEnergy : 0} <span className="text-xs font-normal text-ink-muted">/ 10</span>
            </p>
          </div>
          <div className="w-10 h-10 rounded-xl bg-accent-soft text-accent flex items-center justify-center">
            <Zap className="w-5 h-5" />
          </div>
        </div>

        <div className="p-4 rounded-xl bg-subtle/60 border border-borderSoft flex items-center justify-between">
          <div>
            <p className="text-[11px] font-semibold text-success uppercase tracking-wide">Check-ins</p>
            <p className="text-2xl font-extrabold text-ink mt-1">
              {data ? data.totalCheckIns : 0} <span className="text-xs font-normal text-ink-muted">/ {daysInMonth}</span>
            </p>
          </div>
          <div className="w-10 h-10 rounded-xl bg-success-soft text-success flex items-center justify-center">
            <Sparkles className="w-5 h-5" />
          </div>
        </div>
      </div>

      <div className="space-y-3">
        <div className="flex flex-wrap items-center justify-between gap-2">
          <h3 className="text-sm font-bold text-ink inline-flex items-center gap-1.5">
            <TrendingUp className="w-4 h-4 text-accent" />
            Daily Progression ({monthName})
          </h3>
          {data?.totalCheckIns > 0 && (
            <div className="flex items-center gap-3 text-xs font-semibold">
              <span className="inline-flex items-center gap-1 text-warning">
                <span className="w-2.5 h-2.5 rounded-full bg-warning" /> Mood
              </span>
              <span className="inline-flex items-center gap-1 text-accent">
                <span className="w-2.5 h-2.5 rounded-full bg-accent" /> Energy
              </span>
            </div>
          )}
        </div>

        {loading ? (
          <div className="h-56 flex items-center justify-center text-ink-muted text-xs">Loading trends...</div>
        ) : !data || data.totalCheckIns === 0 ? (
          <div className="py-10 text-center bg-subtle/50 rounded-xl border border-dashed border-borderSoft space-y-2">
            <p className="text-sm font-semibold text-ink">No check-ins recorded for {monthName}</p>
            <p className="text-xs text-ink-muted">Mood and energy trends appear automatically once you check in.</p>
          </div>
        ) : (
          <div className="h-64 w-full min-w-0">
            <ResponsiveContainer width="100%" height="100%">
              <LineChart data={chartData} margin={{ top: 8, right: 10, left: -20, bottom: 0 }}>
                <CartesianGrid strokeDasharray="3 3" stroke="#D8E2DC" />
                <XAxis dataKey="day" stroke="#62736F" tick={{ fontSize: 11 }} />
                <YAxis domain={[0, 10]} ticks={[2, 4, 6, 8, 10]} stroke="#62736F" tick={{ fontSize: 11 }} />
                <Tooltip content={<CustomTooltip />} />
                <Line type="monotone" dataKey="mood" stroke="#D5AD72" strokeWidth={2.5} dot={{ r: 3, fill: '#D5AD72' }} connectNulls name="Mood" />
                <Line type="monotone" dataKey="energy" stroke="#6F9C91" strokeWidth={2.5} dot={{ r: 3, fill: '#6F9C91' }} connectNulls name="Energy" />
              </LineChart>
            </ResponsiveContainer>
          </div>
        )}
      </div>

      {data?.dailyLogs?.some((l) => l.notes && l.notes.trim()) && (
        <div className="space-y-2.5 pt-3 border-t border-borderSoft">
          <h4 className="text-xs font-bold uppercase tracking-wider text-ink-secondary inline-flex items-center gap-1.5">
            <MessageSquare className="w-3.5 h-3.5 text-accent" />
            Reflection Notes ({monthName})
          </h4>
          <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
            {data.dailyLogs
              .filter((l) => l.notes && l.notes.trim())
              .map((log) => (
                <div key={log.id} className="bg-subtle/60 border border-borderSoft p-3 rounded-xl text-xs space-y-1">
                  <div className="flex items-center justify-between">
                    <span className="font-bold text-ink">
                      {new Date(`${log.date}T00:00:00`).toLocaleDateString('en-US', { month: 'short', day: 'numeric' })}
                    </span>
                    <span className="text-[11px] text-ink-muted">Mood {log.moodScore} • Energy {log.energyScore}</span>
                  </div>
                  <p className="text-ink-secondary italic leading-relaxed">"{log.notes}"</p>
                </div>
              ))}
          </div>
        </div>
      )}
    </div>
  );
}
