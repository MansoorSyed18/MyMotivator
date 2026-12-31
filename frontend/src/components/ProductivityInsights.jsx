import React, { useState, useEffect } from 'react';
import api from '../services/api';
import {
  Brain,
  Sun,
  CloudSun,
  Moon,
  Flame,
  TrendingUp,
  TrendingDown,
  Sparkles,
  AlertCircle,
  Award,
  RefreshCw,
  Smile,
  Zap,
  Info,
  ChevronLeft,
  ChevronRight,
} from 'lucide-react';
import { MONTH_NAMES, getCurrentYearMonthKolkata } from '../utils/dateUtils';

export default function ProductivityInsights() {
  const { year: currentActualYear, month: currentActualMonth } = getCurrentYearMonthKolkata();
  const [period, setPeriod] = useState('weekly');
  const [monthlyYear, setMonthlyYear] = useState(currentActualYear);
  const [monthlyMonth, setMonthlyMonth] = useState(currentActualMonth);
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);

  const isCurrentMonthly = monthlyYear === currentActualYear && monthlyMonth === currentActualMonth;

  const fetchInsights = async (selectedPeriod = period, mYear = monthlyYear, mMonth = monthlyMonth) => {
    try {
      setLoading(true);
      let url = `/analytics/productivity?period=${selectedPeriod}`;
      if (selectedPeriod === 'monthly') {
        url += `&date=${mYear}-${String(mMonth).padStart(2, '0')}-01`;
      }
      const res = await api.get(url);
      setData(res.data);
    } catch (err) {
      console.error('Failed to load productivity intelligence', err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchInsights(period, monthlyYear, monthlyMonth);
  }, [period, monthlyYear, monthlyMonth]);

  const changeMonthlyHorizon = (offset) => {
    let m = monthlyMonth + offset;
    let y = monthlyYear;
    if (m > 12) { m = 1; y += 1; }
    if (m < 1) { m = 12; y -= 1; }
    if (y > currentActualYear || (y === currentActualYear && m > currentActualMonth)) return;
    setMonthlyYear(y);
    setMonthlyMonth(m);
  };

  const getInsightStyle = (type) => {
    if (type === 'POSITIVE') {
      return {
        card: 'bg-success-soft/45 border-success-border',
        badge: 'bg-success-soft text-success border-success-border',
        tag: 'Strength',
      };
    }
    if (type === 'IMPROVEMENT') {
      return {
        card: 'bg-warning-soft/45 border-warning-border',
        badge: 'bg-warning-soft text-warning border-warning-border',
        tag: 'Opportunity',
      };
    }
    return {
      card: 'bg-accent-soft/45 border-accent-border',
      badge: 'bg-accent-soft text-accent border-accent-border',
      tag: 'Observation',
    };
  };

  const getInsightIcon = (name) => {
    switch (name) {
      case 'sun': return <Sun className="w-4 h-4 text-warning" />;
      case 'zap': return <Zap className="w-4 h-4 text-accent" />;
      case 'flame': return <Flame className="w-4 h-4 text-warning" />;
      case 'trending-up': return <TrendingUp className="w-4 h-4 text-success" />;
      case 'trending-down': return <TrendingDown className="w-4 h-4 text-danger" />;
      case 'alert-circle': return <AlertCircle className="w-4 h-4 text-warning" />;
      default: return <Sparkles className="w-4 h-4 text-accent" />;
    }
  };

  const getTimeWindowIcon = (name) => {
    if (name === 'Morning') return <Sun className="w-4 h-4 text-warning" />;
    if (name === 'Afternoon') return <CloudSun className="w-4 h-4 text-accent" />;
    return <Moon className="w-4 h-4 text-lavender" />;
  };

  return (
    <div className="lg-card p-5 sm:p-6 space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 pb-4 border-b border-borderSoft">
        <div className="flex items-center gap-3">
          <div className="w-10 h-10 rounded-xl bg-lavender-soft border border-lavender-border flex items-center justify-center text-lavender">
            <Brain className="w-5 h-5" />
          </div>
          <div>
            <h2 className="text-lg font-bold text-ink">Productivity Insights</h2>
            {data && (
              <p className="text-xs text-ink-muted font-mono">
                {data.startDate} to {data.endDate} • {data.dataCoverageSummary}
              </p>
            )}
          </div>
        </div>

        <div className="flex flex-wrap items-center gap-2 flex-shrink-0">
          <div className="bg-subtle p-1 h-9 rounded-xl border border-borderSoft inline-flex items-center">
            <button
              type="button"
              onClick={() => setPeriod('weekly')}
              className={`h-7 px-3 rounded-lg text-xs font-semibold transition-colors whitespace-nowrap ${
                period === 'weekly' ? 'bg-surface text-accent shadow-sm' : 'text-ink-muted hover:text-ink'
              }`}
            >
              Weekly
            </button>
            <button
              type="button"
              onClick={() => setPeriod('monthly')}
              className={`h-7 px-3 rounded-lg text-xs font-semibold transition-colors whitespace-nowrap ${
                period === 'monthly' ? 'bg-surface text-accent shadow-sm' : 'text-ink-muted hover:text-ink'
              }`}
            >
              Monthly
            </button>
          </div>

          {period === 'monthly' && (
            <div className="inline-flex items-center h-9 bg-surface rounded-xl border border-borderSoft px-1 text-xs">
              <button type="button" onClick={() => changeMonthlyHorizon(-1)} className="w-7 h-7 inline-flex items-center justify-center text-ink-secondary hover:text-ink rounded-lg">
                <ChevronLeft className="w-3.5 h-3.5" />
              </button>
              <span className="font-semibold text-ink px-2 font-mono whitespace-nowrap">
                {MONTH_NAMES[monthlyMonth - 1].substring(0, 3)} {monthlyYear}
              </span>
              <button
                type="button"
                onClick={() => changeMonthlyHorizon(1)}
                disabled={isCurrentMonthly}
                className={`w-7 h-7 inline-flex items-center justify-center rounded-lg ${isCurrentMonthly ? 'text-ink-faint cursor-not-allowed' : 'text-ink-secondary hover:text-ink'}`}
              >
                <ChevronRight className="w-3.5 h-3.5" />
              </button>
            </div>
          )}

          <button
            type="button"
            onClick={() => fetchInsights()}
            className="w-9 h-9 inline-flex items-center justify-center text-ink-muted hover:text-accent bg-surface border border-borderSoft hover:bg-accent-soft rounded-xl transition-colors"
            title="Refresh insights"
            aria-label="Refresh insights"
          >
            <RefreshCw className={`w-4 h-4 ${loading ? 'animate-spin' : ''}`} />
          </button>
        </div>
      </div>

      {loading ? (
        <div className="py-12 text-center text-xs text-ink-muted">Analyzing patterns...</div>
      ) : !data ? (
        <div className="py-10 text-center text-xs text-ink-muted">Insights unavailable right now.</div>
      ) : (
        <>
          {/* Time Window Performance */}
          <div className="space-y-3">
            <div className="flex items-center justify-between">
              <h3 className="text-sm font-bold text-ink">Best Productivity Time</h3>
              <span className="text-xs text-ink-muted">
                Strongest: <strong className="text-accent">{data.bestTimePeriod}</strong>
              </span>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-3 gap-4 items-stretch">
              {(data.timeWindows || []).map((w) => (
                <div
                  key={w.windowName}
                  className={`p-4 rounded-xl border flex flex-col justify-between gap-3 h-full min-w-0 ${
                    w.isBest ? 'bg-accent-soft/50 border-accent-border' : 'bg-subtle/60 border-borderSoft'
                  }`}
                >
                  <div className="flex items-center justify-between gap-2">
                    <div className="flex items-center gap-2.5 min-w-0">
                      <div className="w-9 h-9 rounded-lg bg-surface border border-borderSoft flex items-center justify-center flex-shrink-0">
                        {getTimeWindowIcon(w.windowName)}
                      </div>
                      <div className="min-w-0">
                        <p className="text-sm font-bold text-ink truncate">{w.windowName}</p>
                        <p className="text-[11px] text-ink-muted truncate">{w.timeRange}</p>
                      </div>
                    </div>
                    {w.isBest && (
                      <span className="text-[10px] font-bold px-2 py-0.5 rounded-full bg-surface text-accent border border-accent-border flex-shrink-0">
                        Best
                      </span>
                    )}
                  </div>
                  <div className="space-y-1.5">
                    <div className="flex items-baseline justify-between gap-2">
                      <span className="text-2xl font-extrabold text-ink leading-none tabular-nums">{w.completionRate}%</span>
                      <span className="text-[11px] text-ink-muted whitespace-nowrap">{w.totalCompleted}/{w.totalScheduled}</span>
                    </div>
                    <div className="w-full h-1.5 bg-surface rounded-full overflow-hidden border border-borderSoft">
                      <div className="h-full bg-accent rounded-full" style={{ width: `${w.completionRate}%` }} />
                    </div>
                  </div>
                </div>
              ))}
            </div>
          </div>

          {/* Insight Cards */}
          <div className="space-y-3">
            <h3 className="text-sm font-bold text-ink inline-flex items-center gap-1.5">
              <Sparkles className="w-4 h-4 text-lavender" />
              Personalized Observations ({data.insights?.length || 0})
            </h3>
            <div className="lg-insight-grid items-stretch">
              {(data.insights || []).map((insight) => {
                const st = getInsightStyle(insight.type);
                return (
                  <div key={insight.id} className={`p-4 rounded-xl border flex flex-col justify-between gap-2.5 h-full min-w-0 ${st.card}`}>
                    <div className="flex items-center justify-between gap-2">
                      <div className="flex items-center gap-2 min-w-0">
                        <span className="w-7 h-7 rounded-lg bg-surface border border-borderSoft flex items-center justify-center flex-shrink-0">
                          {getInsightIcon(insight.icon)}
                        </span>
                        <h4 className="text-sm font-bold text-ink truncate">{insight.title}</h4>
                      </div>
                      <span className={`text-[10px] font-bold px-2 py-0.5 rounded-full border flex-shrink-0 ${st.badge}`}>
                        {st.tag}
                      </span>
                    </div>
                    <p className="text-xs font-medium text-ink leading-relaxed">{insight.message}</p>
                    <p className="text-[11px] text-ink-muted pt-2 border-t border-borderSoft/80">{insight.explanation}</p>
                  </div>
                );
              })}
            </div>
          </div>

          {/* Observed Mood & Energy Association */}
          {data.moodEnergyCorrelation && (
            <div className="p-4 rounded-xl bg-subtle/60 border border-borderSoft flex flex-col md:flex-row md:items-center justify-between gap-4">
              <div className="space-y-1">
                <div className="inline-flex items-center gap-1.5 text-xs font-bold text-lavender">
                  <Smile className="w-4 h-4" />
                  <span>Observed Wellbeing Association</span>
                </div>
                <p className="text-xs text-ink-secondary leading-relaxed max-w-2xl">
                  {data.moodEnergyCorrelation.correlationInsight}
                </p>
              </div>
              <div className="flex items-center gap-2.5 flex-shrink-0">
                <div className="bg-surface border border-borderSoft px-3.5 py-2 rounded-xl text-center">
                  <span className="text-[10px] uppercase text-ink-muted font-semibold block">High-Focus Energy</span>
                  <span className="text-sm font-bold text-warning">
                    {data.moodEnergyCorrelation.avgEnergyHighProductivityDays !== null
                      ? `${data.moodEnergyCorrelation.avgEnergyHighProductivityDays}/10`
                      : '—'}
                  </span>
                </div>
                <div className="bg-surface border border-borderSoft px-3.5 py-2 rounded-xl text-center">
                  <span className="text-[10px] uppercase text-ink-muted font-semibold block">Low-Focus Energy</span>
                  <span className="text-sm font-bold text-accent">
                    {data.moodEnergyCorrelation.avgEnergyLowProductivityDays !== null
                      ? `${data.moodEnergyCorrelation.avgEnergyLowProductivityDays}/10`
                      : '—'}
                  </span>
                </div>
              </div>
            </div>
          )}

          {/* Previous Period Comparison Strip */}
          {data.consistency && (
            <div className="grid grid-cols-2 sm:grid-cols-4 gap-3 text-xs">
              <div className="p-3 rounded-xl bg-subtle/60 border border-borderSoft">
                <span className="text-ink-muted block text-[11px]">Current Streak</span>
                <strong className="text-base text-ink">{data.consistency.currentStreak} days</strong>
              </div>
              <div className="p-3 rounded-xl bg-subtle/60 border border-borderSoft">
                <span className="text-ink-muted block text-[11px]">Longest Streak</span>
                <strong className="text-base text-ink">{data.consistency.longestStreak} days</strong>
              </div>
              <div className="p-3 rounded-xl bg-subtle/60 border border-borderSoft">
                <span className="text-ink-muted block text-[11px]">Prior Period Rate</span>
                <strong className="text-base text-ink">{data.consistency.previousPeriodConsistencyRate}%</strong>
              </div>
              <div className="p-3 rounded-xl bg-subtle/60 border border-borderSoft flex items-center justify-between">
                <div>
                  <span className="text-ink-muted block text-[11px]">Trend</span>
                  <strong className="text-sm text-ink">
                    {data.consistency.changePercentage > 0 ? `+${data.consistency.changePercentage}%` : `${data.consistency.changePercentage}%`}
                  </strong>
                </div>
                {data.consistency.trendDirection === 'IMPROVED' ? (
                  <Award className="w-4 h-4 text-success" />
                ) : (
                  <Info className="w-4 h-4 text-ink-muted" />
                )}
              </div>
            </div>
          )}
        </>
      )}
    </div>
  );
}
