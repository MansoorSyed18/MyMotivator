import React, { useState, useEffect, useCallback } from 'react';
import api from '../services/api';
import MonthlyMoodAnalytics from '../components/MonthlyMoodAnalytics';
import ProductivityInsights from '../components/ProductivityInsights';
import {
  getTodayKolkata,
  parseYmd,
  shiftMonth,
  shiftDateYmd,
  formatMonthYear,
  MONTH_NAMES,
} from '../utils/dateUtils';
import {
  BarChart,
  Bar,
  XAxis,
  YAxis,
  Tooltip,
  ResponsiveContainer,
  Legend,
  AreaChart,
  Area,
  CartesianGrid,
} from 'recharts';
import {
  BarChart3,
  TrendingUp,
  Award,
  AlertTriangle,
  ChevronLeft,
  ChevronRight,
  Calendar,
  CheckCircle2,
  XCircle,
  Clock,
  Info,
} from 'lucide-react';

const LIGHT_TOOLTIP = {
  backgroundColor: '#F3F6F3',
  borderColor: '#D8E2DC',
  borderRadius: '12px',
  boxShadow: '0 8px 20px rgba(41, 59, 58, 0.10)',
  fontSize: '12px',
  color: '#293B3A',
};

export default function Analytics() {
  const todayStr = getTodayKolkata();
  const initialYm = parseYmd(todayStr);

  // Weekly state (Sun -> Sat)
  const [weekRefDate, setWeekRefDate] = useState(todayStr);
  const [weekly, setWeekly] = useState(null);
  const [loadingWeekly, setLoadingWeekly] = useState(true);

  // Monthly state
  const [monthYear, setMonthYear] = useState(initialYm.year);
  const [monthNum, setMonthNum] = useState(initialYm.month);
  const [monthly, setMonthly] = useState(null);
  const [loadingMonthly, setLoadingMonthly] = useState(true);

  const fetchWeekly = useCallback(async (date) => {
    try {
      setLoadingWeekly(true);
      const res = await api.get(`/analytics/weekly?date=${date}`);
      setWeekly(res.data);
    } catch (err) {
      console.error('Failed to load weekly analytics', err);
    } finally {
      setLoadingWeekly(false);
    }
  }, []);

  const fetchMonthly = useCallback(async (year, month) => {
    try {
      setLoadingMonthly(true);
      const res = await api.get(`/analytics/monthly?year=${year}&month=${month}`);
      setMonthly(res.data);
    } catch (err) {
      console.error('Failed to load monthly analytics', err);
    } finally {
      setLoadingMonthly(false);
    }
  }, []);

  useEffect(() => {
    fetchWeekly(weekRefDate);
  }, [weekRefDate, fetchWeekly]);

  useEffect(() => {
    fetchMonthly(monthYear, monthNum);
  }, [monthYear, monthNum, fetchMonthly]);

  const handleWeekShift = (days) => {
    setWeekRefDate((prev) => shiftDateYmd(prev, days));
  };

  const handleMonthShift = (delta) => {
    const next = shiftMonth(monthYear, monthNum, delta);
    setMonthYear(next.year);
    setMonthNum(next.month);
  };

  const yearOptions = [initialYm.year + 1, initialYm.year, initialYm.year - 1, initialYm.year - 2];

  const monthlyChartData = (monthly?.dailySummaries || []).map((d) => ({
    day: d.dayOfMonth,
    date: d.date,
    completionRate: d.eligible > 0 ? d.completionRate : null,
    completed: d.completed + d.lateCompleted,
    missed: d.missed,
    pending: d.pending,
    upcoming: d.upcoming,
    eligible: d.eligible,
    isFuture: d.isFuture,
  }));

  const WeeklyTooltip = ({ active, payload }) => {
    if (!active || !payload?.length) return null;
    const item = payload[0].payload;
    return (
      <div style={LIGHT_TOOLTIP} className="p-3 border space-y-1">
        <p className="font-bold text-ink">{item.dayOfWeek} ({item.date})</p>
        {item.isFuture ? (
          <p className="text-lavender font-medium">{item.upcoming} upcoming (excluded from rate)</p>
        ) : (
          <>
            <p className="text-success font-medium">On-time: {item.completed} • Late: {item.lateCompleted ?? 0}</p>
            <p className="text-warning font-medium">Pending: {item.pending ?? 0}</p>
            <p className="text-danger font-medium">Missed: {item.missed}</p>
            <p className="text-accent font-bold pt-1 border-t border-borderSoft">Rate: {item.rate}%</p>
          </>
        )}
      </div>
    );
  };

  const MonthlyTooltip = ({ active, payload }) => {
    if (!active || !payload?.length) return null;
    const item = payload[0].payload;
    return (
      <div style={LIGHT_TOOLTIP} className="p-3 border space-y-1">
        <p className="font-bold text-ink">{item.date}</p>
        {item.isFuture ? (
          <p className="text-lavender font-medium">{item.upcoming} upcoming</p>
        ) : item.eligible === 0 ? (
          <p className="text-ink-muted">No scheduled activities</p>
        ) : (
          <>
            <p className="text-accent font-bold">Completion: {item.completionRate}%</p>
            <p className="text-success">Completed: {item.completed} / {item.eligible}</p>
            <p className="text-warning">Pending: {item.pending}</p>
            <p className="text-danger">Missed: {item.missed}</p>
          </>
        )}
      </div>
    );
  };

  return (
    <div className="lg-page space-y-8">
      {/* Page Header */}
      <div className="lg-card p-5 flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div>
          <div className="flex items-center gap-1.5 text-xs font-semibold uppercase tracking-wider text-accent">
            <BarChart3 className="w-3.5 h-3.5" />
            <span>Performance Analytics • Asia/Kolkata</span>
          </div>
          <h1 className="text-2xl font-bold text-ink tracking-tight mt-0.5">
            Analytics & Productivity
          </h1>
          <p className="text-xs text-ink-muted mt-0.5">
            Weekly completion, monthly productivity analysis, and separate wellbeing trends.
          </p>
        </div>

        {/* Formula Clarity Chip */}
        <div className="inline-flex items-center gap-1.5 px-3 py-2 rounded-xl bg-subtle border border-borderSoft text-[11px] text-ink-secondary self-start sm:self-auto">
          <Info className="w-3.5 h-3.5 text-accent flex-shrink-0" />
          <span>Future activities are excluded from completion rates.</span>
        </div>
      </div>

      {/* ================= SECTION 1: WEEKLY COMPLETION PERFORMANCE ================= */}
      <section className="space-y-4">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
          <div>
            <h2 className="text-lg font-bold text-ink">Weekly Completion Performance</h2>
            {weekly && (
              <p className="text-xs text-ink-muted font-mono">
                {weekly.startDate} to {weekly.endDate} (Sun – Sat)
              </p>
            )}
          </div>

          <div className="flex items-center gap-1.5 bg-surface border border-borderSoft rounded-xl p-1 shadow-card self-start sm:self-auto">
            <button
              type="button"
              onClick={() => handleWeekShift(-7)}
              className="p-1.5 rounded-lg text-ink-secondary hover:text-ink hover:bg-subtle transition-colors"
              title="Previous week"
              aria-label="Previous week"
            >
              <ChevronLeft className="w-4 h-4" />
            </button>
            <button
              type="button"
              onClick={() => setWeekRefDate(todayStr)}
              className="px-2.5 py-1 text-xs font-semibold text-accent hover:bg-accent-soft rounded-lg transition-colors"
            >
              This Week
            </button>
            <button
              type="button"
              onClick={() => handleWeekShift(7)}
              className="p-1.5 rounded-lg text-ink-secondary hover:text-ink hover:bg-subtle transition-colors"
              title="Next week"
              aria-label="Next week"
            >
              <ChevronRight className="w-4 h-4" />
            </button>
          </div>
        </div>

        {loadingWeekly ? (
          <div className="lg-card p-12 text-center text-ink-muted text-xs">Loading weekly performance...</div>
        ) : (
          <>
            {/* Weekly KPI Cards */}
            <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-6 gap-3 items-stretch">
              <div className="lg-card p-4">
                <p className="text-[11px] font-semibold text-accent uppercase tracking-wide">Weekly Rate</p>
                <p className="text-2xl font-extrabold text-ink mt-1">
                  {(weekly?.eligibleTasks ?? 0) > 0 ? `${weekly.overallCompletionRate}%` : '—'}
                </p>
                <p className="text-[11px] text-ink-muted mt-0.5">{weekly?.completedTasks ?? 0}/{weekly?.eligibleTasks ?? 0} eligible</p>
              </div>
              <div className="lg-card p-4">
                <p className="text-[11px] font-semibold text-ink-muted uppercase tracking-wide">Scheduled</p>
                <p className="text-2xl font-bold text-ink mt-1">{weekly?.totalTasks ?? 0}</p>
                <p className="text-[11px] text-lavender mt-0.5">{weekly?.upcomingTasks ?? 0} upcoming</p>
              </div>
              <div className="lg-card p-4">
                <p className="text-[11px] font-semibold text-success uppercase tracking-wide">On-Time</p>
                <p className="text-2xl font-bold text-success mt-1">{weekly?.onTimeCompletedTasks ?? 0}</p>
                <p className="text-[11px] text-ink-muted mt-0.5">Completed</p>
              </div>
              <div className="lg-card p-4">
                <p className="text-[11px] font-semibold text-warning uppercase tracking-wide">Late Done</p>
                <p className="text-2xl font-bold text-warning mt-1">{weekly?.lateCompletedTasks ?? 0}</p>
                <p className="text-[11px] text-ink-muted mt-0.5">After deadline</p>
              </div>
              <div className="lg-card p-4">
                <p className="text-[11px] font-semibold text-accent uppercase tracking-wide">Pending</p>
                <p className="text-2xl font-bold text-accent mt-1">{weekly?.pendingTasks ?? 0}</p>
                <p className="text-[11px] text-ink-muted mt-0.5">Active today</p>
              </div>
              <div className="lg-card p-4">
                <p className="text-[11px] font-semibold text-danger uppercase tracking-wide">Missed</p>
                <p className="text-2xl font-bold text-danger mt-1">{weekly?.missedTasks ?? 0}</p>
                <p className="text-[11px] text-ink-muted mt-0.5">Past due</p>
              </div>
            </div>

            {weekly?.personalizedFeedback && (
              <div className="lg-card p-4 bg-accent-soft/50 border-accent-border text-xs text-ink-secondary leading-relaxed">
                <strong className="text-ink">Weekly Summary: </strong>
                {weekly.personalizedFeedback}
              </div>
            )}

            {/* Weekly Charts */}
            <div className="grid grid-cols-1 lg:grid-cols-2 gap-5">
              <div className="lg-card p-5 space-y-3">
                <h3 className="text-sm font-bold text-ink flex items-center gap-2">
                  <BarChart3 className="w-4 h-4 text-accent" />
                  Daily Activity Breakdown
                </h3>
                <div className="h-64 w-full min-w-0">
                  <ResponsiveContainer width="100%" height="100%">
                    <BarChart data={weekly?.dailyStats || []}>
                      <CartesianGrid strokeDasharray="3 3" stroke="#D8E2DC" />
                      <XAxis dataKey="dayOfWeek" stroke="#62736F" tick={{ fontSize: 11 }} />
                      <YAxis stroke="#62736F" tick={{ fontSize: 11 }} allowDecimals={false} />
                      <Tooltip content={<WeeklyTooltip />} />
                      <Legend wrapperStyle={{ fontSize: '11px' }} />
                      <Bar dataKey="completed" name="Completed" stackId="a" fill="#79A58B" radius={[0, 0, 0, 0]} />
                      <Bar dataKey="lateCompleted" name="Late Done" stackId="a" fill="#D5AD72" />
                      <Bar dataKey="pending" name="Pending" stackId="a" fill="#8799B8" />
                      <Bar dataKey="missed" name="Missed" stackId="a" fill="#C98282" radius={[4, 4, 0, 0]} />
                    </BarChart>
                  </ResponsiveContainer>
                </div>
              </div>

              <div className="lg-card p-5 space-y-3">
                <h3 className="text-sm font-bold text-ink flex items-center gap-2">
                  <TrendingUp className="w-4 h-4 text-lavender" />
                  Daily Completion Rate (%)
                </h3>
                <div className="h-64 w-full min-w-0">
                  <ResponsiveContainer width="100%" height="100%">
                    <AreaChart data={(weekly?.dailyStats || []).map((d) => ({ ...d, displayRate: d.eligible > 0 ? d.rate : null }))}>
                      <defs>
                        <linearGradient id="weeklyRateFill" x1="0" y1="0" x2="0" y2="1">
                          <stop offset="5%" stopColor="#6F9C91" stopOpacity={0.28} />
                          <stop offset="95%" stopColor="#6F9C91" stopOpacity={0.03} />
                        </linearGradient>
                      </defs>
                      <CartesianGrid strokeDasharray="3 3" stroke="#D8E2DC" />
                      <XAxis dataKey="dayOfWeek" stroke="#62736F" tick={{ fontSize: 11 }} />
                      <YAxis domain={[0, 100]} stroke="#62736F" tick={{ fontSize: 11 }} />
                      <Tooltip content={<WeeklyTooltip />} />
                      <Area
                        type="monotone"
                        dataKey="displayRate"
                        name="Completion Rate (%)"
                        stroke="#568579"
                        strokeWidth={2.5}
                        fill="url(#weeklyRateFill)"
                        connectNulls
                        dot={{ r: 4, fill: '#568579' }}
                      />
                    </AreaChart>
                  </ResponsiveContainer>
                </div>
              </div>
            </div>
          </>
        )}
      </section>

      {/* ================= SECTION 2: MONTHLY PRODUCTIVITY ANALYSIS ================= */}
      <section className="space-y-4">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
          <div>
            <h2 className="text-lg font-bold text-ink">Monthly Productivity Analysis</h2>
            <p className="text-xs text-ink-muted">
              {formatMonthYear(monthYear, monthNum)} — synchronized with daily activity records
            </p>
          </div>

          <div className="flex flex-wrap items-center gap-2">
            <div className="flex items-center gap-1 bg-surface border border-borderSoft rounded-xl p-1 shadow-card">
              <button
                type="button"
                onClick={() => handleMonthShift(-1)}
                className="p-1.5 rounded-lg text-ink-secondary hover:text-ink hover:bg-subtle"
                aria-label="Previous month"
              >
                <ChevronLeft className="w-4 h-4" />
              </button>
              <select
                value={monthNum}
                onChange={(e) => setMonthNum(Number(e.target.value))}
                className="bg-transparent text-xs font-semibold text-ink px-2 py-1 focus:outline-none"
                aria-label="Select month"
              >
                {MONTH_NAMES.map((name, idx) => (
                  <option key={name} value={idx + 1}>{name}</option>
                ))}
              </select>
              <select
                value={monthYear}
                onChange={(e) => setMonthYear(Number(e.target.value))}
                className="bg-transparent text-xs font-semibold text-ink px-2 py-1 focus:outline-none"
                aria-label="Select year"
              >
                {yearOptions.map((y) => (
                  <option key={y} value={y}>{y}</option>
                ))}
              </select>
              <button
                type="button"
                onClick={() => handleMonthShift(1)}
                className="p-1.5 rounded-lg text-ink-secondary hover:text-ink hover:bg-subtle"
                aria-label="Next month"
              >
                <ChevronRight className="w-4 h-4" />
              </button>
            </div>
          </div>
        </div>

        {loadingMonthly ? (
          <div className="lg-card p-12 text-center text-ink-muted text-xs">Loading monthly analysis...</div>
        ) : (
          <>
            {/* Monthly Headline KPIs */}
            <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4 items-stretch">
              {/* Completion Rate */}
              <div className="lg-card p-5 space-y-2">
                <div className="flex items-center justify-between">
                  <span className="text-[11px] font-bold uppercase tracking-wider text-accent">Monthly Completion</span>
                  <CheckCircle2 className="w-4 h-4 text-accent" />
                </div>
                <p className="text-3xl font-extrabold text-ink">
                  {(monthly?.eligibleScheduled ?? 0) > 0 ? `${monthly.completionPercentage}%` : '—'}
                </p>
                <p className="text-xs text-ink-muted">
                  {monthly?.totalCompletedCount ?? 0} of {monthly?.eligibleScheduled ?? 0} eligible completed
                </p>
                <div className="w-full h-1.5 bg-subtle rounded-full overflow-hidden">
                  <div
                    className="h-full bg-accent rounded-full"
                    style={{ width: `${monthly?.completionPercentage ?? 0}%` }}
                  />
                </div>
              </div>

              {/* Distinct Weighted Timeliness Score */}
              <div className="lg-card p-5 space-y-2">
                <div className="flex items-center justify-between">
                  <span className="text-[11px] font-bold uppercase tracking-wider text-lavender">Timeliness Score</span>
                  <Clock className="w-4 h-4 text-lavender" />
                </div>
                <p className="text-3xl font-extrabold text-ink">
                  {(monthly?.eligibleScheduled ?? 0) > 0 ? `${monthly.weightedProductivityScore}` : '—'}
                </p>
                <p className="text-[11px] text-ink-muted leading-snug">
                  On-time × 1.0 + Late × 0.8 divided by eligible scheduled
                </p>
              </div>

              {/* Consistency */}
              <div className="lg-card p-5 space-y-2">
                <div className="flex items-center justify-between">
                  <span className="text-[11px] font-bold uppercase tracking-wider text-success">Consistency</span>
                  <Calendar className="w-4 h-4 text-success" />
                </div>
                <p className="text-3xl font-extrabold text-ink">
                  {(monthly?.activeDaysWithEligibleTasks ?? 0) > 0 ? `${monthly.consistencyRate}%` : '—'}
                </p>
                <p className="text-xs text-ink-muted">
                  {monthly?.consistentDays ?? 0} of {monthly?.activeDaysWithEligibleTasks ?? 0} active days had completions
                </p>
              </div>

              {/* Best & Lowest Day */}
              <div className="lg-card p-5 space-y-2.5">
                <div className="flex items-center justify-between">
                  <span className="text-[11px] font-bold uppercase tracking-wider text-warning">Day Highlights</span>
                  <Award className="w-4 h-4 text-warning" />
                </div>
                <div className="space-y-1.5 text-xs">
                  <div className="flex items-center justify-between gap-2">
                    <span className="text-ink-muted">Best Day:</span>
                    <span className="font-bold text-success truncate">
                      {monthly?.bestDay ? `${monthly.bestDay.date.slice(5)} (${monthly.bestDay.completionRate}%)` : '—'}
                    </span>
                  </div>
                  <div className="flex items-center justify-between gap-2">
                    <span className="text-ink-muted">Lowest Day:</span>
                    <span className="font-bold text-danger truncate">
                      {monthly?.lowestDay ? `${monthly.lowestDay.date.slice(5)} (${monthly.lowestDay.completionRate}%)` : 'Insufficient data'}
                    </span>
                  </div>
                </div>
              </div>
            </div>

            {/* Monthly Status Breakdown Strip */}
            <div className="lg-card p-4 grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-6 gap-3 text-center text-xs">
              <div className="bg-subtle rounded-xl p-2.5">
                <span className="text-ink-muted block text-[11px]">Total Scheduled</span>
                <strong className="text-base text-ink">{monthly?.totalScheduled ?? 0}</strong>
              </div>
              <div className="bg-accent-soft rounded-xl p-2.5">
                <span className="text-accent block text-[11px]">Completed</span>
                <strong className="text-base text-ink">{monthly?.completedCount ?? 0}</strong>
              </div>
              <div className="bg-warning-soft rounded-xl p-2.5">
                <span className="text-warning block text-[11px]">Late Done</span>
                <strong className="text-base text-ink">{monthly?.lateCompletedCount ?? 0}</strong>
              </div>
              <div className="bg-subtle rounded-xl p-2.5">
                <span className="text-ink-secondary block text-[11px]">Pending</span>
                <strong className="text-base text-ink">{monthly?.pendingCount ?? 0}</strong>
              </div>
              <div className="bg-danger-soft rounded-xl p-2.5">
                <span className="text-danger block text-[11px]">Missed</span>
                <strong className="text-base text-ink">{monthly?.missedCount ?? 0}</strong>
              </div>
              <div className="bg-lavender-soft rounded-xl p-2.5">
                <span className="text-lavender block text-[11px]">Upcoming</span>
                <strong className="text-base text-ink">{monthly?.upcomingCount ?? 0}</strong>
              </div>
            </div>

            {/* Daily Monthly Trend Chart */}
            <div className="lg-card p-5 space-y-3">
              <div className="flex flex-wrap items-center justify-between gap-2">
                <h3 className="text-sm font-bold text-ink">
                  Daily Productivity Trend — {formatMonthYear(monthYear, monthNum)}
                </h3>
                <span className="text-[11px] text-ink-muted">
                  {monthly?.daysInMonth ?? 0} days in month
                </span>
              </div>

              {(monthly?.eligibleScheduled ?? 0) === 0 ? (
                <div className="py-12 text-center text-xs text-ink-muted">
                  No eligible activity records for {formatMonthYear(monthYear, monthNum)} yet.
                </div>
              ) : (
                <div className="h-72 w-full min-w-0">
                  <ResponsiveContainer width="100%" height="100%">
                    <AreaChart data={monthlyChartData} margin={{ top: 10, right: 12, left: -16, bottom: 0 }}>
                      <defs>
                        <linearGradient id="monthlyRateFill" x1="0" y1="0" x2="0" y2="1">
                          <stop offset="5%" stopColor="#A49ABD" stopOpacity={0.30} />
                          <stop offset="95%" stopColor="#A49ABD" stopOpacity={0.03} />
                        </linearGradient>
                      </defs>
                      <CartesianGrid strokeDasharray="3 3" stroke="#D8E2DC" />
                      <XAxis dataKey="day" stroke="#62736F" tick={{ fontSize: 11 }} />
                      <YAxis domain={[0, 100]} stroke="#62736F" tick={{ fontSize: 11 }} />
                      <Tooltip content={<MonthlyTooltip />} />
                      <Area
                        type="monotone"
                        dataKey="completionRate"
                        name="Daily Completion %"
                        stroke="#8478A3"
                        strokeWidth={2.5}
                        fill="url(#monthlyRateFill)"
                        connectNulls
                        dot={{ r: 3, fill: '#8478A3' }}
                      />
                    </AreaChart>
                  </ResponsiveContainer>
                </div>
              )}
            </div>

            {/* Category Breakdown (Auto-fit fills full container width evenly) */}
            {monthly?.categoryStats && Object.keys(monthly.categoryStats).length > 0 && (
              <div className="lg-card p-5 space-y-4">
                <h3 className="text-sm font-bold text-ink">Performance by Category ({formatMonthYear(monthYear, monthNum)})</h3>
                <div className="lg-auto-grid items-stretch">
                  {Object.entries(monthly.categoryStats).map(([cat, stat]) => (
                    <div key={cat} className="p-4 rounded-xl bg-subtle/70 border border-borderSoft flex flex-col justify-between gap-2.5 h-full min-w-0">
                      <div className="flex items-center justify-between gap-2">
                        <span className="text-xs font-bold text-ink truncate">{cat}</span>
                        <span className="text-xs font-mono font-bold text-accent tabular-nums flex-shrink-0">{stat.rate}%</span>
                      </div>
                      <div className="w-full bg-surfaceAlt rounded-full h-1.5 overflow-hidden border border-borderSoft">
                        <div
                          className="bg-accent h-full rounded-full"
                          style={{ width: `${stat.rate}%` }}
                        />
                      </div>
                      <p className="text-[11px] text-ink-muted">
                        {stat.completed} of {stat.total} completed
                      </p>
                    </div>
                  ))}
                </div>
              </div>
            )}
          </>
        )}
      </section>

      {/* ================= SECTION 3: PRODUCTIVITY INTELLIGENCE ================= */}
      <ProductivityInsights />

      {/* ================= SECTION 4: OPTIONAL MOOD & ENERGY DIMENSION ================= */}
      <MonthlyMoodAnalytics />
    </div>
  );
}
