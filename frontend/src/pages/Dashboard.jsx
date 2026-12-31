import React, { useState, useEffect, useCallback } from 'react';
import { Link } from 'react-router-dom';
import api from '../services/api';
import MonthlyCalendar from '../components/MonthlyCalendar';
import StreakHeatmap from '../components/StreakHeatmap';
import DailyMoodCheckIn from '../components/DailyMoodCheckIn';
import LiveClock from '../components/LiveClock';
import {
  getTodayKolkata,
  parseYmd,
  shiftMonth,
  formatDisplayDate,
  formatMonthYear,
} from '../utils/dateUtils';
import {
  CheckCircle2,
  Clock,
  XCircle,
  TrendingUp,
  Calendar,
  CalendarDays,
  ArrowRight,
  CalendarCheck2,
} from 'lucide-react';

export default function Dashboard() {
  const todayStr = getTodayKolkata();
  const initialYm = parseYmd(todayStr);

  const [selectedDate, setSelectedDate] = useState(todayStr);
  const [viewYear, setViewYear] = useState(initialYm.year);
  const [viewMonth, setViewMonth] = useState(initialYm.month);

  const [dailySummary, setDailySummary] = useState(null);
  const [monthlySummary, setMonthlySummary] = useState(null);
  const [streakData, setStreakData] = useState(null);
  const [loadingDaily, setLoadingDaily] = useState(true);
  const [loadingMonthly, setLoadingMonthly] = useState(true);
  const [loadingStreak, setLoadingStreak] = useState(true);

  const fetchDaily = useCallback(async (date) => {
    try {
      setLoadingDaily(true);
      const res = await api.get(`/dashboard?date=${date}`);
      setDailySummary(res.data);
    } catch (err) {
      console.error('Failed to load daily dashboard summary', err);
    } finally {
      setLoadingDaily(false);
    }
  }, []);

  const fetchMonthly = useCallback(async (year, month) => {
    try {
      setLoadingMonthly(true);
      const res = await api.get(`/analytics/monthly?year=${year}&month=${month}`);
      setMonthlySummary(res.data);
    } catch (err) {
      console.error('Failed to load monthly completion summary', err);
    } finally {
      setLoadingMonthly(false);
    }
  }, []);

  const fetchStreak = useCallback(async () => {
    try {
      setLoadingStreak(true);
      const res = await api.get('/streaks');
      setStreakData(res.data);
    } catch (err) {
      console.error('Failed to load streak data', err);
    } finally {
      setLoadingStreak(false);
    }
  }, []);

  useEffect(() => {
    fetchDaily(selectedDate);
  }, [selectedDate, fetchDaily]);

  useEffect(() => {
    fetchMonthly(viewYear, viewMonth);
  }, [viewYear, viewMonth, fetchMonthly]);

  useEffect(() => {
    fetchStreak();
  }, [fetchStreak]);

  const handleSelectDate = (dateStr) => {
    setSelectedDate(dateStr);
    const { year, month } = parseYmd(dateStr);
    if (year !== viewYear || month !== viewMonth) {
      setViewYear(year);
      setViewMonth(month);
    }
  };

  const handlePrevMonth = () => {
    const next = shiftMonth(viewYear, viewMonth, -1);
    setViewYear(next.year);
    setViewMonth(next.month);
  };

  const handleNextMonth = () => {
    const next = shiftMonth(viewYear, viewMonth, 1);
    setViewYear(next.year);
    setViewMonth(next.month);
  };

  const handleJumpToday = () => {
    const t = getTodayKolkata();
    const ym = parseYmd(t);
    setViewYear(ym.year);
    setViewMonth(ym.month);
    setSelectedDate(t);
  };

  const isSelectedFuture = dailySummary?.isFuture ?? selectedDate > todayStr;
  const dailyRate = dailySummary?.completionPercentage ?? 0;
  const monthlyRate = monthlySummary?.completionPercentage ?? 0;
  const monthlyEligible = monthlySummary?.eligibleScheduled ?? 0;

  return (
    <div className="lg-page">
      {/* Header Row with Live Clock */}
      <div className="lg-card p-5 flex flex-col md:flex-row md:items-center justify-between gap-4">
        <div className="space-y-1 min-w-0">
          <div className="flex items-center gap-1.5 text-xs font-semibold uppercase tracking-wider text-accent">
            <Calendar className="w-3.5 h-3.5 flex-shrink-0" />
            <span>Dashboard Overview • Asia/Kolkata</span>
          </div>
          <h1 className="text-2xl font-bold text-ink tracking-tight leading-tight">
            {formatDisplayDate(selectedDate)}
          </h1>
          <p className="text-xs text-ink-muted">
            {selectedDate === todayStr
              ? 'Viewing today’s schedule and monthly progress.'
              : isSelectedFuture
                ? 'Upcoming date — scheduled tasks are excluded from completion rates.'
                : 'Viewing historical activity record.'}
          </p>
        </div>

        <div className="flex-shrink-0 self-start md:self-center">
          <LiveClock />
        </div>
      </div>

      {/* Main Top Grid: Balanced Monthly Calendar (38%) + Right Metric Stack (62%) */}
      <div className="grid grid-cols-1 lg:grid-cols-[minmax(320px,38%)_minmax(0,1fr)] gap-5 items-stretch">
        {/* Monthly Calendar */}
        <div className="lg-card p-5 flex flex-col h-full">
          <MonthlyCalendar
            year={viewYear}
            month={viewMonth}
            selectedDate={selectedDate}
            dailySummaries={monthlySummary?.dailySummaries || []}
            onSelectDate={handleSelectDate}
            onPrevMonth={handlePrevMonth}
            onNextMonth={handleNextMonth}
            onJumpToday={handleJumpToday}
          />
        </div>

        {/* Right Side: Equal-height completion cards + 3 summary cards + Activities shortcut */}
        <div className="flex flex-col gap-5 min-w-0 h-full">
          {/* Two Independent Completion Rate Cards */}
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4 items-stretch">
            {/* A. Daily Completion Rate */}
            <div className="lg-card p-5 flex flex-col justify-between gap-3 h-full">
              <div className="flex items-start justify-between gap-3">
                <div className="min-w-0">
                  <span className="text-[11px] font-bold uppercase tracking-wider text-accent block leading-tight">
                    Daily Completion Rate
                  </span>
                  <p className="text-xs text-ink-muted mt-1 truncate">
                    {formatDisplayDate(selectedDate, { month: 'short', day: 'numeric', year: 'numeric' })}
                  </p>
                </div>
                <div className="w-9 h-9 rounded-xl bg-accent-soft border border-accent-border flex items-center justify-center text-accent flex-shrink-0">
                  <CalendarCheck2 className="w-4 h-4" />
                </div>
              </div>

              {loadingDaily ? (
                <div className="h-14 bg-subtle rounded-xl animate-pulse" />
              ) : isSelectedFuture ? (
                <div className="space-y-1">
                  <div className="text-3xl font-extrabold text-lavender leading-none">—</div>
                  <p className="text-xs text-ink-muted">
                    {dailySummary?.upcomingCount ?? dailySummary?.totalActivities ?? 0} upcoming (excluded)
                  </p>
                </div>
              ) : (
                <div>
                  <div className="flex items-baseline justify-between gap-2">
                    <span className="text-3xl font-extrabold text-ink leading-none tabular-nums">{dailyRate}%</span>
                    <span className="text-xs font-medium text-ink-muted whitespace-nowrap">
                      {dailySummary?.completedActivities ?? 0} / {dailySummary?.eligibleActivities ?? dailySummary?.totalActivities ?? 0} eligible
                    </span>
                  </div>
                  <div className="w-full h-2 bg-subtle rounded-full mt-3 overflow-hidden">
                    <div
                      className="h-full bg-accent rounded-full transition-all duration-500"
                      style={{ width: `${Math.min(100, dailyRate)}%` }}
                    />
                  </div>
                </div>
              )}

              <div className="flex flex-wrap gap-x-3 gap-y-1 pt-2.5 border-t border-borderSoft text-[11px] text-ink-secondary">
                <span>Done: <strong className="text-success tabular-nums">{dailySummary?.completedActivities ?? 0}</strong></span>
                <span>Pending: <strong className="text-warning tabular-nums">{dailySummary?.pendingActivities ?? 0}</strong></span>
                <span>Missed: <strong className="text-danger tabular-nums">{dailySummary?.missedActivities ?? 0}</strong></span>
              </div>
            </div>

            {/* B. Monthly Completion Rate */}
            <div className="lg-card p-5 flex flex-col justify-between gap-3 h-full">
              <div className="flex items-start justify-between gap-3">
                <div className="min-w-0">
                  <span className="text-[11px] font-bold uppercase tracking-wider text-lavender block leading-tight">
                    Monthly Completion Rate
                  </span>
                  <p className="text-xs text-ink-muted mt-1 truncate">
                    {formatMonthYear(viewYear, viewMonth)}
                  </p>
                </div>
                <div className="w-9 h-9 rounded-xl bg-lavender-soft border border-lavender-border flex items-center justify-center text-lavender flex-shrink-0">
                  <TrendingUp className="w-4 h-4" />
                </div>
              </div>

              {loadingMonthly ? (
                <div className="h-14 bg-subtle rounded-xl animate-pulse" />
              ) : monthlyEligible === 0 ? (
                <div className="space-y-1">
                  <div className="text-3xl font-extrabold text-ink-faint leading-none">—</div>
                  <p className="text-xs text-ink-muted">
                    {(monthlySummary?.upcomingCount ?? 0) > 0
                      ? `${monthlySummary.upcomingCount} upcoming this month`
                      : 'No eligible activities'}
                  </p>
                </div>
              ) : (
                <div>
                  <div className="flex items-baseline justify-between gap-2">
                    <span className="text-3xl font-extrabold text-ink leading-none tabular-nums">{monthlyRate}%</span>
                    <span className="text-xs font-medium text-ink-muted whitespace-nowrap">
                      {monthlySummary?.totalCompletedCount ?? 0} / {monthlyEligible} eligible
                    </span>
                  </div>
                  <div className="w-full h-2 bg-subtle rounded-full mt-3 overflow-hidden">
                    <div
                      className="h-full bg-lavender rounded-full transition-all duration-500"
                      style={{ width: `${Math.min(100, monthlyRate)}%` }}
                    />
                  </div>
                </div>
              )}

              <div className="flex flex-wrap gap-x-3 gap-y-1 pt-2.5 border-t border-borderSoft text-[11px] text-ink-secondary">
                <span>Done: <strong className="text-success tabular-nums">{monthlySummary?.totalCompletedCount ?? 0}</strong></span>
                <span>Pending: <strong className="text-warning tabular-nums">{monthlySummary?.pendingCount ?? 0}</strong></span>
                <span>Missed: <strong className="text-danger tabular-nums">{monthlySummary?.missedCount ?? 0}</strong></span>
                {(monthlySummary?.upcomingCount ?? 0) > 0 && (
                  <span>Upcoming: <strong className="text-lavender tabular-nums">{monthlySummary.upcomingCount}</strong></span>
                )}
              </div>
            </div>
          </div>

          {/* Selected Day Equal-Dimension Summary Strip */}
          <div className="grid grid-cols-1 sm:grid-cols-3 gap-4 items-stretch">
            <div className="lg-card p-4 flex items-center justify-between gap-3 h-full">
              <div className="min-w-0">
                <p className="text-[11px] font-semibold text-ink-muted uppercase tracking-wide">Scheduled</p>
                <p className="text-2xl font-bold text-ink mt-1 leading-none tabular-nums">{dailySummary?.totalActivities ?? 0}</p>
              </div>
              <div className="w-9 h-9 rounded-xl bg-accent-soft text-accent flex items-center justify-center flex-shrink-0">
                <Clock className="w-4 h-4" />
              </div>
            </div>

            <div className="lg-card p-4 flex items-center justify-between gap-3 h-full">
              <div className="min-w-0">
                <p className="text-[11px] font-semibold text-ink-muted uppercase tracking-wide">Completed</p>
                <p className="text-2xl font-bold text-success mt-1 leading-none tabular-nums">{dailySummary?.completedActivities ?? 0}</p>
              </div>
              <div className="w-9 h-9 rounded-xl bg-success-soft text-success flex items-center justify-center flex-shrink-0">
                <CheckCircle2 className="w-4 h-4" />
              </div>
            </div>

            <div className="lg-card p-4 flex items-center justify-between gap-3 h-full">
              <div className="min-w-0">
                <p className="text-[11px] font-semibold text-ink-muted uppercase tracking-wide">Missed</p>
                <p className="text-2xl font-bold text-danger mt-1 leading-none tabular-nums">{dailySummary?.missedActivities ?? 0}</p>
              </div>
              <div className="w-9 h-9 rounded-xl bg-danger-soft text-danger flex items-center justify-center flex-shrink-0">
                <XCircle className="w-4 h-4" />
              </div>
            </div>
          </div>

          {/* Activities Workspace Shortcut */}
          <div className="lg-card p-5 mt-auto flex flex-col sm:flex-row sm:items-center justify-between gap-4 bg-gradient-to-r from-surface to-accent-soft/60">
            <div className="space-y-1 min-w-0">
              <div className="flex items-center gap-1.5 text-xs font-bold text-accent uppercase tracking-wider">
                <CalendarDays className="w-4 h-4 flex-shrink-0" />
                <span>Activities Workspace</span>
              </div>
              <h2 className="text-base font-bold text-ink leading-snug">
                {dailySummary?.totalActivities ?? 0} {isSelectedFuture ? 'upcoming' : 'scheduled'} on {formatDisplayDate(selectedDate, { month: 'short', day: 'numeric' })}
              </h2>
              <p className="text-xs text-ink-muted">
                Mark completions, add reflection notes, or browse upcoming days in a clean split layout.
              </p>
            </div>
            <Link
              to={`/activities?date=${selectedDate}`}
              className="lg-btn-primary h-10 px-4 flex-shrink-0 group self-start sm:self-center"
            >
              <span>Open Activities</span>
              <ArrowRight className="w-4 h-4 group-hover:translate-x-0.5 transition-transform" />
            </Link>
          </div>
        </div>
      </div>

      {/* Day Streak & 35-Day Heatmap */}
      <StreakHeatmap
        streakData={streakData}
        loading={loadingStreak}
        onDateSelect={handleSelectDate}
        selectedDate={selectedDate}
      />

      {/* Daily Mood & Energy Check-in */}
      <DailyMoodCheckIn />
    </div>
  );
}
