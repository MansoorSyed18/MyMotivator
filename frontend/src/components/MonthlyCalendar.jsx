import React from 'react';
import { ChevronLeft, ChevronRight } from 'lucide-react';
import {
  WEEKDAYS_SHORT,
  getDaysInMonth,
  getFirstWeekdayOfMonth,
  formatYmd,
  formatMonthYear,
  getTodayKolkata,
} from '../utils/dateUtils';

/**
 * Reusable Monthly Calendar Grid (Sunday -> Saturday).
 * - Equal cell widths & fixed inner row heights so numbers and dots never shift.
 * - Strictly renders only dates belonging to the active month.
 */
export default function MonthlyCalendar({
  year,
  month,
  selectedDate,
  dailySummaries = [],
  onSelectDate,
  onPrevMonth,
  onNextMonth,
  onJumpToday,
  compact = false,
}) {
  const todayStr = getTodayKolkata();
  const daysInMonth = getDaysInMonth(year, month);
  const firstWeekday = getFirstWeekdayOfMonth(year, month);

  const summaryMap = {};
  for (const item of dailySummaries) {
    summaryMap[item.date] = item;
  }

  const leadingBlanks = Array.from({ length: firstWeekday }, (_, i) => i);
  const monthDays = Array.from({ length: daysInMonth }, (_, i) => i + 1);
  const cellHeightClass = compact ? 'h-10' : 'h-11';

  const getCellStyle = (summary, isSelected, isToday) => {
    if (isSelected) {
      return 'bg-accent text-white border-accent font-semibold shadow-sm';
    }
    if (isToday) {
      return 'bg-accent-soft text-accent border-accent/50 font-semibold ring-1 ring-inset ring-accent/25';
    }
    if (summary && summary.eligible > 0) {
      if (summary.missed > 0 && summary.completed + summary.lateCompleted === 0) {
        return 'bg-danger-soft text-ink border-danger-border hover:border-danger/60';
      }
      if (summary.pending > 0 && summary.completed + summary.lateCompleted === 0) {
        return 'bg-warning-soft text-ink border-warning-border hover:border-warning/60';
      }
      if (summary.completed + summary.lateCompleted === summary.eligible) {
        return 'bg-success-soft text-ink border-success-border hover:border-success/60';
      }
      return 'bg-surface text-ink border-borderSoft hover:bg-subtle';
    }
    if (summary && summary.isFuture && summary.upcoming > 0) {
      return 'bg-lavender-soft/60 text-ink-secondary border-lavender-border/70 hover:border-lavender';
    }
    return 'bg-surface text-ink-secondary border-borderSoft/80 hover:bg-subtle hover:text-ink';
  };

  return (
    <div className="flex flex-col h-full gap-3 min-w-0">
      {/* Aligned Calendar Header */}
      <div className="flex items-center justify-between gap-2 min-w-0">
        <div className="flex items-center gap-1.5 min-w-0 flex-1">
          <button
            type="button"
            onClick={onPrevMonth}
            className="w-8 h-8 inline-flex items-center justify-center rounded-lg border border-borderSoft bg-surface hover:bg-subtle text-ink-secondary hover:text-ink transition-colors flex-shrink-0"
            title="Previous month"
            aria-label="Previous month"
          >
            <ChevronLeft className="w-4 h-4" />
          </button>
          <span className="text-sm font-bold text-ink text-center flex-1 min-w-0 truncate px-1">
            {formatMonthYear(year, month)}
          </span>
          <button
            type="button"
            onClick={onNextMonth}
            className="w-8 h-8 inline-flex items-center justify-center rounded-lg border border-borderSoft bg-surface hover:bg-subtle text-ink-secondary hover:text-ink transition-colors flex-shrink-0"
            title="Next month"
            aria-label="Next month"
          >
            <ChevronRight className="w-4 h-4" />
          </button>
        </div>

        {onJumpToday && (
          <button
            type="button"
            onClick={onJumpToday}
            className="h-8 px-2.5 inline-flex items-center justify-center rounded-lg text-[11px] font-semibold text-accent bg-accent-soft hover:bg-accent-border/50 border border-accent-border transition-colors flex-shrink-0"
          >
            Today
          </button>
        )}
      </div>

      {/* Weekday Labels — identical 7-column track */}
      <div className="grid grid-cols-7 gap-1.5 text-center">
        {WEEKDAYS_SHORT.map((d) => (
          <div
            key={d}
            className="h-6 flex items-center justify-center text-[11px] font-semibold text-ink-muted uppercase tracking-wide"
          >
            {compact ? d.substring(0, 2) : d}
          </div>
        ))}
      </div>

      {/* Day Grid — equal width & height cells, fixed inner dot slot */}
      <div className="grid grid-cols-7 gap-1.5">
        {leadingBlanks.map((blank) => (
          <div key={`blank-${blank}`} className={cellHeightClass} aria-hidden="true" />
        ))}

        {monthDays.map((dayNum) => {
          const dateStr = formatYmd(year, month, dayNum);
          const summary = summaryMap[dateStr];
          const isSelected = selectedDate === dateStr;
          const isToday = dateStr === todayStr;

          const completedAll = summary ? summary.completed + summary.lateCompleted : 0;
          const hasCompleted = completedAll > 0;
          const hasPending = summary ? summary.pending > 0 : false;
          const hasMissed = summary ? summary.missed > 0 : false;
          const hasUpcoming = summary ? summary.isFuture && summary.upcoming > 0 : false;

          const tooltipParts = [dateStr];
          if (summary) {
            if (summary.isFuture) {
              tooltipParts.push(`${summary.upcoming} upcoming`);
            } else if (summary.eligible > 0) {
              tooltipParts.push(`${completedAll}/${summary.eligible} done`);
              if (summary.pending > 0) tooltipParts.push(`${summary.pending} pending`);
              if (summary.missed > 0) tooltipParts.push(`${summary.missed} missed`);
            } else {
              tooltipParts.push('No activities');
            }
          }

          return (
            <button
              key={dateStr}
              type="button"
              onClick={() => onSelectDate && onSelectDate(dateStr)}
              title={tooltipParts.join(' • ')}
              className={`${cellHeightClass} w-full rounded-xl border text-xs flex flex-col items-center justify-center gap-0.5 transition-colors ${getCellStyle(
                summary,
                isSelected,
                isToday
              )}`}
            >
              <span className="h-4 leading-4 font-medium tabular-nums">{dayNum}</span>
              <span className="h-1.5 flex items-center justify-center gap-0.5">
                {hasCompleted && (
                  <span className={`w-1.5 h-1.5 rounded-full ${isSelected ? 'bg-[#F3F6F3]' : 'bg-success'}`} />
                )}
                {hasPending && (
                  <span className={`w-1.5 h-1.5 rounded-full ${isSelected ? 'bg-[#F4ECDE]' : 'bg-warning'}`} />
                )}
                {hasMissed && (
                  <span className={`w-1.5 h-1.5 rounded-full ${isSelected ? 'bg-[#F3E4E4]' : 'bg-danger'}`} />
                )}
                {hasUpcoming && (
                  <span className={`w-1.5 h-1.5 rounded-full ${isSelected ? 'bg-[#ECE8F3]' : 'bg-lavender'}`} />
                )}
              </span>
            </button>
          );
        })}
      </div>

      {/* Legend aligned cleanly at bottom of card */}
      <div className="mt-auto pt-3 border-t border-borderSoft flex flex-wrap items-center justify-between gap-x-3 gap-y-1.5 text-[11px] text-ink-muted">
        <span className="inline-flex items-center gap-1.5 whitespace-nowrap">
          <span className="w-2 h-2 rounded-full bg-success flex-shrink-0" />
          Completed
        </span>
        <span className="inline-flex items-center gap-1.5 whitespace-nowrap">
          <span className="w-2 h-2 rounded-full bg-warning flex-shrink-0" />
          Pending
        </span>
        <span className="inline-flex items-center gap-1.5 whitespace-nowrap">
          <span className="w-2 h-2 rounded-full bg-danger flex-shrink-0" />
          Missed
        </span>
        <span className="inline-flex items-center gap-1.5 whitespace-nowrap">
          <span className="w-2 h-2 rounded-full bg-lavender flex-shrink-0" />
          Upcoming
        </span>
      </div>
    </div>
  );
}
