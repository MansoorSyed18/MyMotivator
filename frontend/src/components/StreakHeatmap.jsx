import React, { useState } from 'react';
import { Flame, Trophy, Calendar, CheckCircle2, Info } from 'lucide-react';

const DAYS_OF_WEEK = ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'];

export default function StreakHeatmap({ streakData, loading, onDateSelect, selectedDate }) {
  const [hoveredDay, setHoveredDay] = useState(null);

  if (loading || !streakData) {
    return (
      <div className="lg-card p-6 animate-pulse space-y-4">
        <div className="h-5 w-44 bg-subtle rounded" />
        <div className="h-28 bg-subtle rounded-xl" />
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
    lastCompletedDate = null,
  } = streakData;

  const weeks = [];
  for (let i = 0; i < heatmapDays.length; i += 7) {
    weeks.push(heatmapDays.slice(i, i + 7));
  }

  const getCellColor = (day) => {
    if (day.isFuture) {
      return 'bg-subtle/60 border-borderSoft/70 text-ink-faint border-dashed cursor-not-allowed';
    }
    switch (day.densityLevel) {
      case 4:
        return 'bg-success border-success text-white font-bold';
      case 3:
        return 'bg-accent border-accent text-white font-semibold';
      case 2:
        return 'bg-accent/55 border-accent/60 text-white font-medium';
      case 1:
        return 'bg-accent-soft border-accent-border text-accent font-medium';
      case 0:
      default:
        return 'bg-subtle border-borderSoft text-ink-muted hover:border-slate-300';
    }
  };

  return (
    <div className="grid grid-cols-1 lg:grid-cols-12 gap-5 items-stretch">
      {/* Day Streak Card */}
      <div className="lg:col-span-4 lg-card p-5 flex flex-col justify-between gap-4 h-full">
        <div>
          <div className="flex items-center justify-between gap-2">
            <div className="flex items-center gap-2">
              <div className="w-8 h-8 rounded-xl bg-warning-soft border border-warning-border flex items-center justify-center text-warning">
                <Flame className="w-4 h-4" />
              </div>
              <span className="text-xs font-bold uppercase tracking-wider text-ink-secondary">Day Streak</span>
            </div>
            <div className="flex items-center gap-1 px-2.5 py-1 bg-subtle border border-borderSoft rounded-full text-[11px] text-ink-secondary">
              <Trophy className="w-3 h-3 text-warning" />
              <span>Best: <strong className="text-ink">{longestStreak}d</strong></span>
            </div>
          </div>

          <div className="mt-4 flex items-baseline gap-2">
            <span className="text-4xl font-extrabold tracking-tight text-ink">{currentStreak}</span>
            <span className="text-sm font-medium text-ink-muted">days</span>
          </div>

          <div className="mt-3">
            {streakActiveToday ? (
              <span className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full text-xs font-semibold bg-success-soft border border-success-border text-success">
                <CheckCircle2 className="w-3.5 h-3.5" />
                <span>Active Today</span>
              </span>
            ) : (
              <span className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full text-xs font-semibold bg-warning-soft border border-warning-border text-warning">
                <Flame className="w-3.5 h-3.5" />
                <span>Complete a task today</span>
              </span>
            )}
          </div>
        </div>

        <div className="pt-3 border-t border-borderSoft space-y-1.5">
          <p className="text-xs text-ink-secondary leading-relaxed">{summaryMessage}</p>
          <div className="flex items-center justify-between text-[11px] text-ink-muted">
            <span>Total Completed: <strong className="text-ink">{totalCompletedTasks}</strong></span>
            {lastCompletedDate && (
              <span>Last: {new Date(`${lastCompletedDate}T00:00:00`).toLocaleDateString('en-US', { month: 'short', day: 'numeric' })}</span>
            )}
          </div>
        </div>
      </div>

      {/* 35-Day Heatmap */}
      <div className="lg:col-span-8 lg-card p-5 flex flex-col justify-between gap-4 h-full">
        <div>
          <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-2 pb-3 border-b border-borderSoft">
            <div className="flex items-center gap-2">
              <Calendar className="w-4 h-4 text-accent" />
              <h2 className="text-sm font-bold text-ink">35-Day Activity Heatmap</h2>
              <span className="text-[11px] bg-subtle text-ink-muted px-2 py-0.5 rounded-md border border-borderSoft">
                Last 5 Weeks
              </span>
            </div>

            <div className="text-xs text-ink-muted min-h-[1.5rem] flex items-center">
              {hoveredDay ? (
                <div className="flex items-center gap-1.5 bg-accent-soft px-2.5 py-1 rounded-lg border border-accent-border text-ink">
                  <span className="font-semibold">
                    {new Date(`${hoveredDay.date}T00:00:00`).toLocaleDateString('en-US', { weekday: 'short', month: 'short', day: 'numeric' })}:
                  </span>
                  <span>
                    {hoveredDay.isFuture
                      ? 'Upcoming'
                      : `${hoveredDay.completedCount}/${hoveredDay.totalCount} completed`}
                  </span>
                </div>
              ) : (
                <span className="inline-flex items-center gap-1 text-[11px]">
                  <Info className="w-3.5 h-3.5" />
                  <span>Click any cell to view that day</span>
                </span>
              )}
            </div>
          </div>

          <div className="mt-3 overflow-x-auto">
            <div className="min-w-[400px]">
              <div className="grid grid-cols-12 gap-1.5 mb-1 text-[11px] font-semibold text-ink-muted text-center">
                <div className="col-span-2 text-left pl-1">Day</div>
                {weeks.map((_, wIdx) => (
                  <div key={wIdx} className="col-span-2">
                    {wIdx === weeks.length - 1 ? 'This Week' : `W${wIdx + 1}`}
                  </div>
                ))}
              </div>

              {DAYS_OF_WEEK.map((dayName, dayIdx) => (
                <div key={dayName} className="grid grid-cols-12 gap-1.5 items-center my-1">
                  <div className="col-span-2 text-xs font-medium text-ink-muted pl-1">{dayName}</div>
                  {weeks.map((week, wIdx) => {
                    const day = week[dayIdx];
                    if (!day) return <div key={wIdx} className="col-span-2" />;
                    const isSelected = selectedDate === day.date;
                    return (
                      <button
                        key={day.date}
                        type="button"
                        disabled={day.isFuture}
                        onClick={() => onDateSelect && onDateSelect(day.date)}
                        onMouseEnter={() => setHoveredDay(day)}
                        onMouseLeave={() => setHoveredDay(null)}
                        className={`col-span-2 h-8 rounded-lg border text-[11px] flex items-center justify-center gap-0.5 transition-all ${getCellColor(day)} ${
                          day.isToday ? 'ring-2 ring-warning/60 ring-offset-1 ring-offset-surface' : ''
                        } ${isSelected ? 'ring-2 ring-accent ring-offset-1 ring-offset-surface' : ''}`}
                      >
                        <span>{new Date(`${day.date}T00:00:00`).getDate()}</span>
                      </button>
                    );
                  })}
                </div>
              ))}
            </div>
          </div>
        </div>

        <div className="pt-3 border-t border-borderSoft flex flex-wrap items-center justify-between gap-2 text-[11px] text-ink-muted">
          <span className="inline-flex items-center gap-1.5">
            <span className="w-2.5 h-2.5 rounded-full bg-warning inline-block" />
            Today highlighted
          </span>
          <div className="flex items-center gap-1">
            <span className="mr-1">Less</span>
            <span className="w-3.5 h-3.5 rounded bg-subtle border border-borderSoft" />
            <span className="w-3.5 h-3.5 rounded bg-accent-soft border border-accent-border" />
            <span className="w-3.5 h-3.5 rounded bg-accent/55 border border-accent/60" />
            <span className="w-3.5 h-3.5 rounded bg-accent border border-accent" />
            <span className="w-3.5 h-3.5 rounded bg-success border border-success" />
            <span className="ml-1">More</span>
          </div>
        </div>
      </div>
    </div>
  );
}
