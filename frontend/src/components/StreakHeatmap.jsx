import React, { useState } from 'react';
import { Flame, Trophy, Calendar, Sparkles, CheckCircle2, ChevronRight, Info } from 'lucide-react';

const DAYS_OF_WEEK = ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'];

export default function StreakHeatmap({ streakData, loading, onDateSelect, selectedDate }) {
  const [hoveredDay, setHoveredDay] = useState(null);

  if (loading || !streakData) {
    return (
      <div className="bg-slate-800/60 backdrop-blur-md border border-slate-700/50 p-6 rounded-2xl animate-pulse">
        <div className="h-6 w-48 bg-slate-700 rounded mb-4"></div>
        <div className="h-24 bg-slate-700/40 rounded-xl"></div>
      </div>
    );
  }

  const {
    currentStreak = 0,
    longestStreak = 0,
    streakActiveToday = false,
    summaryMessage = '',
    heatmapDays = [],
    totalCompletedTasks = 0,
    lastCompletedDate = null
  } = streakData;

  // Group 35 days into 5 weeks of 7 days
  const weeks = [];
  for (let i = 0; i < heatmapDays.length; i += 7) {
    weeks.push(heatmapDays.slice(i, i + 7));
  }

  const getCellColor = (day) => {
    if (day.isFuture) {
      return 'bg-slate-900/40 border-slate-800/60 text-slate-700 border-dashed cursor-not-allowed';
    }
    switch (day.densityLevel) {
      case 4:
        return 'bg-gradient-to-br from-sky-400 to-emerald-400 border-sky-300 text-slate-950 font-black shadow-md shadow-sky-500/20';
      case 3:
        return 'bg-sky-500 border-sky-400 text-white font-bold shadow-sm shadow-sky-600/30';
      case 2:
        return 'bg-sky-700 border-sky-600 text-sky-100 font-semibold';
      case 1:
        return 'bg-sky-950 border-sky-800/80 text-sky-300';
      case 0:
      default:
        return 'bg-slate-800/80 border-slate-700/50 text-slate-500 hover:border-slate-500';
    }
  };

  return (
    <div className="grid grid-cols-1 lg:grid-cols-12 gap-5">
      {/* Day Streak Hero Card (4 Columns on LG) */}
      <div className="lg:col-span-4 bg-gradient-to-br from-slate-800/90 via-slate-850/80 to-slate-900 border border-amber-500/30 rounded-2xl p-6 relative overflow-hidden shadow-xl flex flex-col justify-between">
        {/* Background Ambient Glow */}
        <div className="absolute -top-12 -right-12 w-36 h-36 bg-amber-500/10 rounded-full blur-3xl pointer-events-none" />

        <div>
          <div className="flex items-center justify-between">
            <div className="flex items-center space-x-2">
              <div className="w-8 h-8 rounded-xl bg-gradient-to-tr from-amber-500 to-orange-500 flex items-center justify-center text-white shadow-lg shadow-orange-500/30">
                <Flame className="w-5 h-5 fill-amber-200 text-amber-200 animate-pulse" />
              </div>
              <span className="text-xs font-bold uppercase tracking-wider text-amber-400">Day Streak</span>
            </div>
            
            <div className="flex items-center space-x-1 px-2.5 py-1 bg-slate-800/90 border border-slate-700 rounded-full text-[11px] text-slate-300">
              <Trophy className="w-3 h-3 text-amber-400" />
              <span>Record: <strong className="text-white">{longestStreak}d</strong></span>
            </div>
          </div>

          <div className="mt-4 flex items-baseline space-x-2">
            <span className="text-5xl font-black tracking-tight text-white">{currentStreak}</span>
            <span className="text-base font-semibold text-slate-400">days streak</span>
          </div>

          {/* Status Badge */}
          <div className="mt-3">
            {streakActiveToday ? (
              <span className="inline-flex items-center space-x-1.5 px-3 py-1 rounded-full text-xs font-semibold bg-emerald-500/15 border border-emerald-500/30 text-emerald-400">
                <CheckCircle2 className="w-3.5 h-3.5" />
                <span>Streak Protected Today</span>
              </span>
            ) : (
              <span className="inline-flex items-center space-x-1.5 px-3 py-1 rounded-full text-xs font-semibold bg-amber-500/15 border border-amber-500/30 text-amber-400">
                <Flame className="w-3.5 h-3.5 text-amber-400" />
                <span>Action Needed Today</span>
              </span>
            )}
          </div>
        </div>

        <div className="mt-5 pt-4 border-t border-slate-700/60">
          <p className="text-xs text-slate-300 font-medium leading-relaxed">
            {summaryMessage}
          </p>
          <div className="mt-2 flex items-center justify-between text-[11px] text-slate-400">
            <span>Total Completed Habits: <strong className="text-sky-400 font-bold">{totalCompletedTasks}</strong></span>
            {lastCompletedDate && (
              <span>Last: {new Date(lastCompletedDate + 'T00:00:00').toLocaleDateString('en-US', { month: 'short', day: 'numeric' })}</span>
            )}
          </div>
        </div>
      </div>

      {/* 35-Day Consistency Heatmap (8 Columns on LG) */}
      <div className="lg:col-span-8 bg-slate-800/70 backdrop-blur-md border border-slate-700/60 rounded-2xl p-6 shadow-xl flex flex-col justify-between">
        <div>
          {/* Header */}
          <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-2 pb-4 border-b border-slate-700/50">
            <div className="flex items-center space-x-2">
              <Calendar className="w-4 h-4 text-sky-400" />
              <h2 className="text-sm font-bold text-white uppercase tracking-wider">35-Day Activity Heatmap</h2>
              <span className="text-xs bg-slate-700/60 text-slate-400 px-2 py-0.5 rounded-md">Last 5 Weeks</span>
            </div>

            {/* Hover Tooltip / Date Info Banner */}
            <div className="text-xs text-slate-300 min-h-[1.5rem] flex items-center">
              {hoveredDay ? (
                <div className="flex items-center space-x-2 bg-slate-900/90 px-3 py-1 rounded-lg border border-sky-500/30 animate-fadeIn">
                  <span className="font-bold text-sky-300">
                    {new Date(hoveredDay.date + 'T00:00:00').toLocaleDateString('en-US', { weekday: 'short', month: 'short', day: 'numeric' })}:
                  </span>
                  <span>{hoveredDay.isFuture ? 'Future Date' : `${hoveredDay.completedCount} completed (${hoveredDay.totalCount} scheduled)`}</span>
                  {hoveredDay.isToday && <span className="text-amber-400 font-bold ml-1">• Today</span>}
                </div>
              ) : (
                <span className="text-slate-400 flex items-center space-x-1">
                  <Info className="w-3.5 h-3.5 text-slate-500" />
                  <span>Hover or click any cell to inspect or navigate</span>
                </span>
              )}
            </div>
          </div>

          {/* Heatmap Grid Matrix (7 Weekdays x 5 Weeks) */}
          <div className="mt-4 overflow-x-auto">
            <div className="min-w-[420px]">
              {/* Week Headers */}
              <div className="grid grid-cols-12 gap-1.5 mb-1.5 text-[11px] font-semibold text-slate-400 text-center">
                <div className="col-span-2 text-left pl-1">Day</div>
                {weeks.map((_, wIdx) => (
                  <div key={wIdx} className="col-span-2">
                    {wIdx === weeks.length - 1 ? 'This Week' : `Week ${wIdx + 1}`}
                  </div>
                ))}
              </div>

              {/* 7 Day Rows */}
              {DAYS_OF_WEEK.map((dayName, dayIdx) => (
                <div key={dayName} className="grid grid-cols-12 gap-1.5 items-center my-1.5">
                  {/* Row Label (Mon, Tue, ...) */}
                  <div className="col-span-2 text-xs font-medium text-slate-400 pl-1">
                    {dayName}
                  </div>

                  {/* 5 Week Cells for this Weekday */}
                  {weeks.map((week, wIdx) => {
                    const day = week[dayIdx];
                    if (!day) return <div key={wIdx} className="col-span-2" />;

                    const isCurrentSelection = selectedDate === day.date;
                    const isTodayCell = day.isToday;

                    return (
                      <button
                        key={day.date}
                        disabled={day.isFuture}
                        onClick={() => onDateSelect && onDateSelect(day.date)}
                        onMouseEnter={() => setHoveredDay(day)}
                        onMouseLeave={() => setHoveredDay(null)}
                        className={`col-span-2 h-9 rounded-xl border transition-all duration-200 flex flex-col items-center justify-center relative group ${getCellColor(day)} ${
                          isTodayCell ? 'ring-2 ring-amber-400 ring-offset-2 ring-offset-slate-900 font-bold' : ''
                        } ${isCurrentSelection ? 'outline outline-2 outline-sky-400 scale-105 z-10' : ''}`}
                      >
                        <span className="text-[11px]">
                          {new Date(day.date + 'T00:00:00').getDate()}
                        </span>
                        {!day.isFuture && day.completedCount > 0 && (
                          <span className="text-[9px] opacity-80 leading-none">
                            {day.completedCount}✓
                          </span>
                        )}
                      </button>
                    );
                  })}
                </div>
              ))}
            </div>
          </div>
        </div>

        {/* Legend */}
        <div className="mt-4 pt-3 border-t border-slate-700/50 flex flex-wrap items-center justify-between gap-3 text-xs text-slate-400">
          <div className="flex items-center space-x-2">
            <span className="flex items-center space-x-1">
              <span className="w-2.5 h-2.5 rounded-full bg-amber-400 inline-block"></span>
              <span>Today highlighted</span>
            </span>
          </div>

          <div className="flex items-center space-x-1.5">
            <span className="text-[11px] text-slate-500 mr-1">Less</span>
            <div className="w-4 h-4 rounded-md bg-slate-800 border border-slate-700/60" title="0 completions" />
            <div className="w-4 h-4 rounded-md bg-sky-950 border border-sky-800/80" title="1-2 completions" />
            <div className="w-4 h-4 rounded-md bg-sky-700 border border-sky-600" title="3-4 completions" />
            <div className="w-4 h-4 rounded-md bg-sky-500 border border-sky-400" title="5-6 completions" />
            <div className="w-4 h-4 rounded-md bg-gradient-to-br from-sky-400 to-emerald-400 border border-sky-300" title="7+ completions" />
            <span className="text-[11px] text-slate-500 ml-1">More</span>
          </div>
        </div>
      </div>
    </div>
  );
}
