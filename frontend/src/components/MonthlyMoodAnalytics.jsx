import React, { useState, useEffect } from 'react';
import api from '../services/api';
import { 
  ResponsiveContainer, 
  LineChart, 
  Line, 
  XAxis, 
  YAxis, 
  Tooltip, 
  CartesianGrid 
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
  CheckCircle2,
  X
} from 'lucide-react';

const MONTH_NAMES = [
  'January', 'February', 'March', 'April', 'May', 'June',
  'July', 'August', 'September', 'October', 'November', 'December'
];

export default function MonthlyMoodAnalytics() {
  const today = new Date();
  const currentActualYear = today.getFullYear();
  const currentActualMonth = today.getMonth() + 1; // 1-12

  const [currentYear, setCurrentYear] = useState(currentActualYear);
  const [currentMonth, setCurrentMonth] = useState(currentActualMonth);
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [showMonthPicker, setShowMonthPicker] = useState(false);

  const isCurrentMonth = currentYear === currentActualYear && currentMonth === currentActualMonth;
  const isFutureMonth = (y, m) => {
    if (y > currentActualYear) return true;
    if (y === currentActualYear && m > currentActualMonth) return true;
    return false;
  };

  const fetchMonthlyData = async (year, month) => {
    try {
      setLoading(true);
      const res = await api.get(`/mood/monthly?year=${year}&month=${month}`);
      setData(res.data);
    } catch (err) {
      console.error('Failed to load monthly mood analytics', err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchMonthlyData(currentYear, currentMonth);
  }, [currentYear, currentMonth]);

  const changeMonth = (offset) => {
    let newMonth = currentMonth + offset;
    let newYear = currentYear;
    if (newMonth > 12) {
      newMonth = 1;
      newYear += 1;
    } else if (newMonth < 1) {
      newMonth = 12;
      newYear -= 1;
    }
    // Prevent navigating into the future
    if (isFutureMonth(newYear, newMonth)) {
      return;
    }
    setCurrentYear(newYear);
    setCurrentMonth(newMonth);
  };

  const selectSpecificMonthYear = (year, month) => {
    if (isFutureMonth(year, month)) return;
    setCurrentYear(year);
    setCurrentMonth(month);
    setShowMonthPicker(false);
  };

  const goToCurrentMonth = () => {
    setCurrentYear(currentActualYear);
    setCurrentMonth(currentActualMonth);
    setShowMonthPicker(false);
  };

  const monthName = new Date(currentYear, currentMonth - 1, 1).toLocaleDateString('en-US', {
    month: 'long',
    year: 'numeric'
  });

  // Prepare full month array (1 to daysInMonth) so chart shows all days
  const daysInMonth = data?.daysInMonth || 30;
  const logsMap = {};
  if (data?.dailyLogs) {
    data.dailyLogs.forEach((log) => {
      const dayNum = parseInt(log.date.split('-')[2], 10);
      logsMap[dayNum] = log;
    });
  }

  const chartData = [];
  for (let d = 1; d <= daysInMonth; d++) {
    const log = logsMap[d];
    chartData.push({
      day: d,
      date: `${currentYear}-${String(currentMonth).padStart(2, '0')}-${String(d).padStart(2, '0')}`,
      mood: log ? log.moodScore : null,
      energy: log ? log.energyScore : null,
      notes: log ? log.notes : null
    });
  }

  const CustomTooltip = ({ active, payload, label }) => {
    if (active && payload && payload.length) {
      const item = payload[0].payload;
      return (
        <div className="bg-slate-900/95 border border-slate-700 p-3 rounded-xl shadow-2xl text-xs space-y-1.5 backdrop-blur-md">
          <p className="font-bold text-white flex items-center space-x-1">
            <Calendar className="w-3.5 h-3.5 text-sky-400" />
            <span>Day {label} ({item.date})</span>
          </p>
          {item.mood !== null ? (
            <>
              <div className="flex items-center space-x-2 text-amber-400 font-semibold">
                <Smile className="w-3.5 h-3.5" />
                <span>Mood: {item.mood} / 10</span>
              </div>
              <div className="flex items-center space-x-2 text-sky-400 font-semibold">
                <Zap className="w-3.5 h-3.5" />
                <span>Energy: {item.energy} / 10</span>
              </div>
              {item.notes && (
                <div className="mt-1 pt-1 border-t border-slate-800 text-slate-300 italic max-w-xs break-words">
                  "{item.notes}"
                </div>
              )}
            </>
          ) : (
            <p className="text-slate-500 italic">No check-in recorded</p>
          )}
        </div>
      );
    }
    return null;
  };

  const availableYears = [currentActualYear, currentActualYear - 1, currentActualYear - 2];

  return (
    <div className="bg-slate-800/80 backdrop-blur-md border border-slate-700/60 rounded-2xl p-6 shadow-xl space-y-6">
      {/* Header and Controls */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4 pb-4 border-b border-slate-700/50">
        <div>
          <div className="flex items-center space-x-2 text-xs font-semibold uppercase tracking-wider text-rose-400">
            <Heart className="w-3.5 h-3.5" />
            <span>Habit & Wellbeing Correlation</span>
          </div>
          <h2 className="text-xl sm:text-2xl font-extrabold text-white mt-1">
            Monthly Mood & Energy Trends
          </h2>
          <p className="text-xs text-slate-400 mt-0.5">
            Visualize your daily emotional rhythm, vitality levels, and monthly consistency.
          </p>
        </div>

        {/* Month Navigation & Historical Picker Button */}
        <div className="flex flex-wrap items-center gap-2">
          {/* Dedicated View Past Months Button */}
          <button
            onClick={() => setShowMonthPicker(!showMonthPicker)}
            className={`flex items-center space-x-1.5 px-3 py-2 text-xs font-bold rounded-xl border transition-all ${
              showMonthPicker
                ? 'bg-sky-500 text-white border-sky-400 shadow-md shadow-sky-500/20'
                : 'bg-slate-900/80 hover:bg-slate-800 text-slate-300 hover:text-white border-slate-700'
            }`}
            title="Browse past recorded months"
          >
            <History className="w-3.5 h-3.5 text-sky-400" />
            <span>View Past Months</span>
          </button>

          {!isCurrentMonth && (
            <button
              onClick={goToCurrentMonth}
              className="px-2.5 py-2 text-xs font-semibold bg-emerald-500/15 hover:bg-emerald-500/25 text-emerald-300 rounded-xl border border-emerald-500/30 transition-colors"
              title="Jump back to current month"
            >
              Current Month
            </button>
          )}

          {/* Stepper controls */}
          <div className="flex items-center bg-slate-900 rounded-xl border border-slate-700 p-1">
            <button
              onClick={() => changeMonth(-1)}
              className="p-2 text-slate-400 hover:text-white hover:bg-slate-800 rounded-lg transition-colors"
              title="Previous Month"
            >
              <ChevronLeft className="w-4 h-4" />
            </button>
            <span className="text-xs font-bold text-white px-3 min-w-[130px] text-center">
              {monthName}
            </span>
            <button
              onClick={() => changeMonth(1)}
              disabled={isCurrentMonth}
              className={`p-2 rounded-lg transition-colors ${
                isCurrentMonth
                  ? 'text-slate-600 cursor-not-allowed'
                  : 'text-slate-400 hover:text-white hover:bg-slate-800'
              }`}
              title={isCurrentMonth ? 'Cannot navigate into future months' : 'Next Month'}
            >
              <ChevronRight className="w-4 h-4" />
            </button>
          </div>
        </div>
      </div>

      {/* Month & Year Selection Interface (Toggled by "View Past Months") */}
      {showMonthPicker && (
        <div className="bg-slate-900/95 border border-sky-500/30 rounded-2xl p-5 shadow-2xl space-y-4 animate-in fade-in duration-200">
          <div className="flex items-center justify-between border-b border-slate-800 pb-3">
            <div className="flex items-center space-x-2">
              <Calendar className="w-4 h-4 text-sky-400" />
              <h3 className="text-sm font-bold text-white">Historical Month Selector</h3>
            </div>
            <button
              onClick={() => setShowMonthPicker(false)}
              className="p-1 text-slate-400 hover:text-white rounded-lg transition-colors"
            >
              <X className="w-4 h-4" />
            </button>
          </div>

          <div className="space-y-4">
            {availableYears.map((yr) => (
              <div key={yr} className="space-y-2">
                <div className="text-xs font-bold text-slate-400 uppercase tracking-wider">{yr}</div>
                <div className="grid grid-cols-3 sm:grid-cols-6 gap-2">
                  {MONTH_NAMES.map((name, idx) => {
                    const mNum = idx + 1;
                    const isFuture = isFutureMonth(yr, mNum);
                    const isSelected = yr === currentYear && mNum === currentMonth;
                    return (
                      <button
                        key={name}
                        disabled={isFuture}
                        onClick={() => selectSpecificMonthYear(yr, mNum)}
                        className={`px-2.5 py-2 text-xs font-semibold rounded-xl border text-center transition-all ${
                          isSelected
                            ? 'bg-sky-500 text-white border-sky-400 shadow-md shadow-sky-500/30'
                            : isFuture
                            ? 'bg-slate-950/40 border-slate-800/40 text-slate-600 cursor-not-allowed'
                            : 'bg-slate-800/80 hover:bg-slate-700 border-slate-700 text-slate-300 hover:text-white'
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
        </div>
      )}

      {/* Metric Cards Row */}
      <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
        {/* Average Mood */}
        <div className="bg-slate-900/60 border border-amber-500/30 rounded-2xl p-4 flex items-center justify-between">
          <div>
            <p className="text-xs font-semibold text-amber-400 uppercase tracking-wider">Average Mood</p>
            <h3 className="text-3xl font-extrabold text-white mt-1">
              {data ? data.averageMood : 0} <span className="text-base font-normal text-slate-400">/ 10</span>
            </h3>
            <p className="text-[11px] text-slate-400 mt-0.5">
              {data && data.totalCheckIns > 0
                ? data.averageMood >= 8
                  ? 'High positivity month ✨'
                  : data.averageMood >= 6
                  ? 'Balanced mindset 🙂'
                  : 'Low mood dip 🌧️'
                : 'No check-ins recorded'}
            </p>
          </div>
          <div className="w-12 h-12 rounded-xl bg-amber-500/10 border border-amber-500/30 flex items-center justify-center text-amber-400">
            <Smile className="w-6 h-6" />
          </div>
        </div>

        {/* Average Energy */}
        <div className="bg-slate-900/60 border border-sky-500/30 rounded-2xl p-4 flex items-center justify-between">
          <div>
            <p className="text-xs font-semibold text-sky-400 uppercase tracking-wider">Average Energy</p>
            <h3 className="text-3xl font-extrabold text-white mt-1">
              {data ? data.averageEnergy : 0} <span className="text-base font-normal text-slate-400">/ 10</span>
            </h3>
            <p className="text-[11px] text-slate-400 mt-0.5">
              {data && data.totalCheckIns > 0
                ? data.averageEnergy >= 8
                  ? 'Peak vitality month ⚡'
                  : data.averageEnergy >= 6
                  ? 'Steady daily stamina 🔋'
                  : 'Rest required 🪫'
                : 'No check-ins recorded'}
            </p>
          </div>
          <div className="w-12 h-12 rounded-xl bg-sky-500/10 border border-sky-500/30 flex items-center justify-center text-sky-400">
            <Zap className="w-6 h-6" />
          </div>
        </div>

        {/* Check-ins Logged */}
        <div className="bg-slate-900/60 border border-emerald-500/30 rounded-2xl p-4 flex items-center justify-between">
          <div>
            <p className="text-xs font-semibold text-emerald-400 uppercase tracking-wider">Check-ins Logged</p>
            <h3 className="text-3xl font-extrabold text-white mt-1">
              {data ? data.totalCheckIns : 0} <span className="text-base font-normal text-slate-400">/ {daysInMonth}</span>
            </h3>
            <p className="text-[11px] text-slate-400 mt-0.5">
              {data && daysInMonth > 0 ? `${Math.round((data.totalCheckIns / daysInMonth) * 100)}% monthly coverage` : '0% coverage'}
            </p>
          </div>
          <div className="w-12 h-12 rounded-xl bg-emerald-500/10 border border-emerald-500/30 flex items-center justify-center text-emerald-400">
            <Sparkles className="w-6 h-6" />
          </div>
        </div>
      </div>

      {/* Chart Section or Friendly Empty State */}
      <div className="bg-slate-900/50 border border-slate-700/60 rounded-2xl p-5">
        <div className="flex items-center justify-between mb-4">
          <div className="flex items-center space-x-2">
            <TrendingUp className="w-4 h-4 text-sky-400" />
            <h3 className="text-sm font-bold text-white uppercase tracking-wider">
              Daily Mood & Energy Progression ({monthName})
            </h3>
          </div>
          {data && data.totalCheckIns > 0 && (
            <div className="flex items-center space-x-4 text-xs font-semibold">
              <span className="flex items-center space-x-1.5 text-amber-400">
                <span className="w-2.5 h-2.5 rounded-full bg-amber-400 inline-block"></span>
                <span>Mood (1–10)</span>
              </span>
              <span className="flex items-center space-x-1.5 text-sky-400">
                <span className="w-2.5 h-2.5 rounded-full bg-sky-400 inline-block"></span>
                <span>Energy (1–10)</span>
              </span>
            </div>
          )}
        </div>

        {loading ? (
          <div className="h-64 flex items-center justify-center text-slate-400 text-xs">
            <span>Loading monthly trends...</span>
          </div>
        ) : !data || data.totalCheckIns === 0 ? (
          <div className="py-12 px-4 text-center space-y-3">
            <div className="w-12 h-12 rounded-2xl bg-slate-800/80 border border-slate-700 flex items-center justify-center mx-auto text-slate-500">
              <Calendar className="w-6 h-6 text-slate-500" />
            </div>
            <h4 className="text-sm font-bold text-slate-200">No Check-in Data for {monthName}</h4>
            <p className="text-xs text-slate-400 max-w-sm mx-auto leading-relaxed">
              No mood or energy ratings were recorded for this month. Historical records will automatically be visualized here whenever check-ins are logged.
            </p>
            {!isCurrentMonth && (
              <button
                onClick={goToCurrentMonth}
                className="mt-2 inline-flex items-center space-x-1.5 px-3.5 py-1.5 bg-sky-500/20 hover:bg-sky-500/30 text-sky-400 text-xs font-semibold rounded-xl border border-sky-500/30 transition-colors"
              >
                <span>Return to Current Month</span>
              </button>
            )}
          </div>
        ) : (
          <div className="h-64 sm:h-72 w-full">
            <ResponsiveContainer width="100%" height="100%">
              <LineChart data={chartData} margin={{ top: 10, right: 10, left: -20, bottom: 0 }}>
                <CartesianGrid strokeDasharray="3 3" stroke="#334155" opacity={0.5} />
                <XAxis 
                  dataKey="day" 
                  stroke="#94a3b8" 
                  tick={{ fontSize: 11 }}
                  tickLine={false}
                />
                <YAxis 
                  domain={[0, 10]} 
                  ticks={[2, 4, 6, 8, 10]} 
                  stroke="#94a3b8" 
                  tick={{ fontSize: 11 }}
                  tickLine={false}
                />
                <Tooltip content={<CustomTooltip />} />
                <Line
                  type="monotone"
                  dataKey="mood"
                  stroke="#f59e0b"
                  strokeWidth={2.5}
                  dot={{ fill: '#f59e0b', r: 3 }}
                  activeDot={{ r: 6, fill: '#fbbf24', stroke: '#fff', strokeWidth: 2 }}
                  connectNulls={true}
                  name="Mood"
                />
                <Line
                  type="monotone"
                  dataKey="energy"
                  stroke="#38bdf8"
                  strokeWidth={2.5}
                  dot={{ fill: '#38bdf8', r: 3 }}
                  activeDot={{ r: 6, fill: '#7dd3fc', stroke: '#fff', strokeWidth: 2 }}
                  connectNulls={true}
                  name="Energy"
                />
              </LineChart>
            </ResponsiveContainer>
          </div>
        )}
      </div>

      {/* Monthly Notes List (Personal Reflection Journal Entries) */}
      {data && data.dailyLogs && data.dailyLogs.filter(l => l.notes && l.notes.trim().length > 0).length > 0 ? (
        <div className="bg-slate-900/40 border border-slate-700/60 rounded-2xl p-5">
          <h4 className="text-xs font-bold uppercase tracking-wider text-slate-300 flex items-center space-x-2 mb-3">
            <MessageSquare className="w-3.5 h-3.5 text-sky-400" />
            <span>Personal Reflection Journal Entries ({monthName})</span>
          </h4>
          <div className="grid grid-cols-1 md:grid-cols-2 gap-3 max-h-60 overflow-y-auto pr-1">
            {data.dailyLogs
              .filter(l => l.notes && l.notes.trim().length > 0)
              .map(log => (
                <div key={log.id} className="bg-slate-800/60 border border-slate-700/50 p-3 rounded-xl text-xs space-y-1">
                  <div className="flex items-center justify-between text-slate-400">
                    <span className="font-bold text-white">
                      {new Date(log.date + 'T00:00:00').toLocaleDateString('en-US', { month: 'short', day: 'numeric' })}
                    </span>
                    <span className="text-[11px] text-amber-400 font-medium">
                      Mood: {log.moodScore} • Energy: {log.energyScore}
                    </span>
                  </div>
                  <p className="text-slate-300 italic text-[11px] leading-relaxed">
                    "{log.notes}"
                  </p>
                </div>
              ))}
          </div>
        </div>
      ) : data && data.totalCheckIns > 0 ? (
        <div className="p-4 bg-slate-900/30 rounded-xl border border-slate-800 text-xs text-slate-500 italic text-center">
          No written reflection notes attached to check-ins for {monthName}.
        </div>
      ) : null}
    </div>
  );
}
