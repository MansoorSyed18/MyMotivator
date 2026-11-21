import React, { useState, useEffect } from 'react';
import api from '../services/api';
import { 
  ResponsiveContainer, 
  AreaChart, 
  Area, 
  BarChart, 
  Bar, 
  XAxis, 
  YAxis, 
  Tooltip, 
  CartesianGrid, 
  Legend 
} from 'recharts';
import { 
  Brain, 
  Sun, 
  CloudSun, 
  Moon, 
  Flame, 
  TrendingUp, 
  TrendingDown, 
  CheckCircle2, 
  XCircle, 
  Clock, 
  Sparkles, 
  AlertCircle, 
  Award, 
  RefreshCw, 
  Calendar, 
  Smile, 
  Zap, 
  Info,
  ChevronLeft,
  ChevronRight 
} from 'lucide-react';

export default function ProductivityInsights() {
  const today = new Date();
  const currentActualYear = today.getFullYear();
  const currentActualMonth = today.getMonth() + 1;

  const [period, setPeriod] = useState('weekly');
  const [monthlyYear, setMonthlyYear] = useState(currentActualYear);
  const [monthlyMonth, setMonthlyMonth] = useState(currentActualMonth);
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);

  const isCurrentMonthly = monthlyYear === currentActualYear && monthlyMonth === currentActualMonth;

  const fetchInsights = async (selectedPeriod, mYear = monthlyYear, mMonth = monthlyMonth) => {
    try {
      setLoading(true);
      let url = `/analytics/productivity?period=${selectedPeriod}`;
      if (selectedPeriod === 'monthly') {
        const dateStr = `${mYear}-${String(mMonth).padStart(2, '0')}-01`;
        url += `&date=${dateStr}`;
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
    let newM = monthlyMonth + offset;
    let newY = monthlyYear;
    if (newM > 12) {
      newM = 1;
      newY += 1;
    } else if (newM < 1) {
      newM = 12;
      newY -= 1;
    }
    if (newY > currentActualYear || (newY === currentActualYear && newM > currentActualMonth)) {
      return;
    }
    setMonthlyYear(newY);
    setMonthlyMonth(newM);
  };

  const monthlyHorizonLabel = new Date(monthlyYear, monthlyMonth - 1, 1).toLocaleDateString('en-US', {
    month: 'short',
    year: 'numeric'
  });

  const getInsightStyle = (type) => {
    switch (type) {
      case 'POSITIVE':
        return {
          border: 'border-emerald-500/40',
          bg: 'bg-emerald-950/20',
          iconBg: 'bg-emerald-500/10 text-emerald-400 border-emerald-500/30',
          badge: 'bg-emerald-500/20 text-emerald-300 border-emerald-500/40',
          tag: 'Positive Strength'
        };
      case 'IMPROVEMENT':
        return {
          border: 'border-amber-500/40',
          bg: 'bg-amber-950/20',
          iconBg: 'bg-amber-500/10 text-amber-400 border-amber-500/30',
          badge: 'bg-amber-500/20 text-amber-300 border-amber-500/40',
          tag: 'Growth Opportunity'
        };
      case 'NEUTRAL':
      default:
        return {
          border: 'border-sky-500/40',
          bg: 'bg-sky-950/20',
          iconBg: 'bg-sky-500/10 text-sky-400 border-sky-500/30',
          badge: 'bg-sky-500/20 text-sky-300 border-sky-500/40',
          tag: 'Pattern Observation'
        };
    }
  };

  const getInsightIcon = (iconName) => {
    switch (iconName) {
      case 'sun':
        return <Sun className="w-5 h-5 text-amber-400" />;
      case 'zap':
        return <Zap className="w-5 h-5 text-sky-400" />;
      case 'flame':
        return <Flame className="w-5 h-5 text-orange-400" />;
      case 'trending-up':
        return <TrendingUp className="w-5 h-5 text-emerald-400" />;
      case 'trending-down':
        return <TrendingDown className="w-5 h-5 text-rose-400" />;
      case 'alert-circle':
        return <AlertCircle className="w-5 h-5 text-amber-400" />;
      default:
        return <Sparkles className="w-5 h-5 text-sky-400" />;
    }
  };

  const getTimeWindowIcon = (name) => {
    if (name === 'Morning') return <Sun className="w-5 h-5 text-amber-400" />;
    if (name === 'Afternoon') return <CloudSun className="w-5 h-5 text-sky-400" />;
    return <Moon className="w-5 h-5 text-indigo-400" />;
  };

  const CustomChartTooltip = ({ active, payload, label }) => {
    if (active && payload && payload.length) {
      const item = payload[0].payload;
      return (
        <div className="bg-slate-900/95 border border-slate-700 p-3 rounded-xl shadow-2xl text-xs space-y-1.5 backdrop-blur-md">
          <p className="font-bold text-white flex items-center space-x-1">
            <Calendar className="w-3.5 h-3.5 text-sky-400" />
            <span>{item.date} ({item.dayOfWeek})</span>
          </p>
          <div className="text-emerald-400 font-semibold">
            Completion: {item.completionRate}% ({item.completed}/{item.totalScheduled} tasks)
          </div>
          {item.moodScore !== null && (
            <div className="text-amber-400">
              Mood Check-in: {item.moodScore}/10 • Energy: {item.energyScore}/10
            </div>
          )}
        </div>
      );
    }
    return null;
  };

  return (
    <div className="bg-slate-800/80 backdrop-blur-md border border-slate-700/60 rounded-2xl p-6 shadow-xl space-y-7 relative overflow-hidden">
      {/* Background ambient light */}
      <div className="absolute top-0 right-1/4 w-96 h-96 bg-gradient-to-b from-sky-500/10 via-indigo-500/5 to-transparent rounded-full blur-3xl pointer-events-none" />

      {/* Header & Period Switcher */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4 pb-5 border-b border-slate-700/60">
        <div className="flex items-center space-x-3">
          <div className="w-10 h-10 rounded-xl bg-gradient-to-tr from-sky-500 to-indigo-600 flex items-center justify-center text-white shadow-lg shadow-sky-500/20">
            <Brain className="w-6 h-6" />
          </div>
          <div>
            <div className="flex items-center space-x-2">
              <h2 className="text-xl sm:text-2xl font-black text-white">Productivity Intelligence</h2>
              <span className="text-[11px] font-bold uppercase tracking-wider bg-sky-500/15 border border-sky-500/30 text-sky-300 px-2.5 py-0.5 rounded-full">
                AI Analytics Engine
              </span>
            </div>
            {data && (
              <p className="text-xs text-slate-400 mt-1 font-mono">
                {data.startDate} to {data.endDate} • {data.dataCoverageSummary}
              </p>
            )}
          </div>
        </div>

        {/* Period Selector Tabs */}
        <div className="flex items-center space-x-2">
          <div className="bg-slate-900/90 p-1 rounded-xl border border-slate-700 flex items-center">
            <button
              onClick={() => setPeriod('weekly')}
              className={`px-3.5 py-1.5 rounded-lg text-xs font-bold transition-all ${
                period === 'weekly'
                  ? 'bg-sky-500 text-white shadow-md shadow-sky-500/30'
                  : 'text-slate-400 hover:text-white'
              }`}
            >
              Weekly Horizon
            </button>
            <button
              onClick={() => setPeriod('monthly')}
              className={`px-3.5 py-1.5 rounded-lg text-xs font-bold transition-all ${
                period === 'monthly'
                  ? 'bg-sky-500 text-white shadow-md shadow-sky-500/30'
                  : 'text-slate-400 hover:text-white'
              }`}
            >
              Monthly Horizon
            </button>
          </div>

          {/* Historical Month Stepper when Monthly Horizon is active */}
          {period === 'monthly' && (
            <div className="flex items-center bg-slate-900/90 rounded-xl border border-slate-700 p-1 text-xs">
              <button
                onClick={() => changeMonthlyHorizon(-1)}
                className="p-1.5 text-slate-400 hover:text-white hover:bg-slate-800 rounded-lg transition-colors"
                title="Previous Month"
              >
                <ChevronLeft className="w-3.5 h-3.5" />
              </button>
              <span className="font-bold text-white px-2 font-mono min-w-[70px] text-center">
                {monthlyHorizonLabel}
              </span>
              <button
                onClick={() => changeMonthlyHorizon(1)}
                disabled={isCurrentMonthly}
                className={`p-1.5 rounded-lg transition-colors ${
                  isCurrentMonthly
                    ? 'text-slate-600 cursor-not-allowed'
                    : 'text-slate-400 hover:text-white hover:bg-slate-800'
                }`}
                title={isCurrentMonthly ? 'Current month reached' : 'Next Month'}
              >
                <ChevronRight className="w-3.5 h-3.5" />
              </button>
            </div>
          )}

          <button
            onClick={() => fetchInsights(period)}
            className="p-2 text-slate-400 hover:text-white hover:bg-slate-700/60 rounded-xl transition-colors"
            title="Refresh Intelligence Data"
          >
            <RefreshCw className={`w-4 h-4 ${loading ? 'animate-spin text-sky-400' : ''}`} />
          </button>
        </div>
      </div>

      {loading ? (
        <div className="py-20 text-center text-slate-400 text-xs space-y-3">
          <div className="w-8 h-8 border-4 border-sky-500 border-t-transparent rounded-full animate-spin mx-auto" />
          <p>Analyzing productivity patterns, time windows, and mood correlation...</p>
        </div>
      ) : !data ? (
        <div className="py-12 text-center text-slate-400 text-xs">
          <AlertCircle className="w-8 h-8 text-amber-400 mx-auto mb-2" />
          <p>Failed to load productivity intelligence. Please check server connection.</p>
        </div>
      ) : (
        <>
          {/* Section A: Key Performance Indicators */}
          <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
            {/* Completion Percentage */}
            <div className="bg-slate-900/70 border border-slate-700/60 rounded-2xl p-4 flex flex-col justify-between">
              <span className="text-xs font-semibold text-slate-400 uppercase tracking-wider">Overall Completion</span>
              <div className="my-2">
                <span className="text-3xl sm:text-4xl font-black text-white">{data.overallCompletionRate}%</span>
                <div className="w-full bg-slate-800 rounded-full h-2 mt-2 overflow-hidden border border-slate-700">
                  <div 
                    className="bg-gradient-to-r from-sky-500 to-emerald-400 h-2 rounded-full transition-all duration-700"
                    style={{ width: `${data.overallCompletionRate}%` }}
                  />
                </div>
              </div>
              <span className="text-[11px] text-slate-400">
                {data.totalCompleted} of {data.totalScheduled} completed
              </span>
            </div>

            {/* Time Peak Period */}
            <div className="bg-slate-900/70 border border-amber-500/30 rounded-2xl p-4 flex flex-col justify-between">
              <div className="flex items-center justify-between">
                <span className="text-xs font-semibold text-amber-400 uppercase tracking-wider">Peak Time Window</span>
                <Award className="w-4 h-4 text-amber-400" />
              </div>
              <div className="my-2">
                <h3 className="text-2xl font-black text-white">{data.bestTimePeriod}</h3>
                <p className="text-[11px] text-slate-400 mt-0.5">Highest execution follow-through</p>
              </div>
              <span className="text-[11px] text-amber-300 font-semibold">
                Lowest: {data.lowestTimePeriod}
              </span>
            </div>

            {/* Streak & Consistency */}
            <div className="bg-slate-900/70 border border-orange-500/30 rounded-2xl p-4 flex flex-col justify-between">
              <div className="flex items-center justify-between">
                <span className="text-xs font-semibold text-orange-400 uppercase tracking-wider">Active Streak</span>
                <Flame className="w-4 h-4 text-orange-400" />
              </div>
              <div className="my-2 flex items-baseline space-x-1.5">
                <span className="text-3xl sm:text-4xl font-black text-white">{data.consistency.currentStreak}</span>
                <span className="text-xs text-slate-400">days</span>
              </div>
              <span className="text-[11px] text-slate-400">
                Best Record: <strong className="text-white">{data.consistency.longestStreak} days</strong>
              </span>
            </div>

            {/* Period Comparison Trend */}
            <div className={`bg-slate-900/70 rounded-2xl p-4 flex flex-col justify-between border ${
              data.consistency.trendDirection === 'IMPROVED'
                ? 'border-emerald-500/40'
                : data.consistency.trendDirection === 'DECLINED'
                ? 'border-rose-500/40'
                : 'border-slate-700/60'
            }`}>
              <div className="flex items-center justify-between">
                <span className="text-xs font-semibold text-slate-400 uppercase tracking-wider">Prior Period Trend</span>
                {data.consistency.trendDirection === 'IMPROVED' ? (
                  <TrendingUp className="w-4 h-4 text-emerald-400" />
                ) : data.consistency.trendDirection === 'DECLINED' ? (
                  <TrendingDown className="w-4 h-4 text-rose-400" />
                ) : (
                  <Info className="w-4 h-4 text-sky-400" />
                )}
              </div>
              <div className="my-2">
                <h3 className="text-2xl font-black text-white">
                  {data.consistency.changePercentage > 0 ? `+${data.consistency.changePercentage}%` : `${data.consistency.changePercentage}%`}
                </h3>
                <p className="text-[11px] text-slate-400 mt-0.5">
                  vs previous {period.toLowerCase()} ({data.consistency.previousPeriodConsistencyRate}%)
                </p>
              </div>
              <span className={`text-[11px] font-bold ${
                data.consistency.trendDirection === 'IMPROVED' ? 'text-emerald-400' : data.consistency.trendDirection === 'DECLINED' ? 'text-rose-400' : 'text-slate-400'
              }`}>
                {data.consistency.trendDirection}
              </span>
            </div>
          </div>

          {/* Section B: Time-Based Productivity Comparison */}
          <div className="bg-slate-900/60 border border-slate-700/60 rounded-2xl p-5 space-y-4">
            <div className="flex items-center justify-between">
              <div>
                <h3 className="text-sm font-bold text-white uppercase tracking-wider flex items-center space-x-2">
                  <span>Time-of-Day Execution Performance</span>
                </h3>
                <p className="text-xs text-slate-400 mt-0.5">
                  Comparing morning, afternoon, and evening task follow-through
                </p>
              </div>
              <span className="text-xs bg-slate-800 text-slate-300 px-3 py-1 rounded-xl border border-slate-700 font-medium">
                Peak: <strong className="text-amber-400">{data.bestTimePeriod}</strong>
              </span>
            </div>

            <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
              {data.timeWindows.map((window) => (
                <div 
                  key={window.windowName} 
                  className={`p-4 rounded-xl border transition-all ${
                    window.isBest
                      ? 'bg-gradient-to-b from-amber-500/10 to-slate-900/80 border-amber-500/40 shadow-lg shadow-amber-500/10'
                      : window.isLowest
                      ? 'bg-slate-900/80 border-slate-700/60'
                      : 'bg-slate-900/60 border-slate-700/40'
                  }`}
                >
                  <div className="flex items-center justify-between">
                    <div className="flex items-center space-x-2">
                      <div className="p-2 rounded-lg bg-slate-800/80 border border-slate-700">
                        {getTimeWindowIcon(window.windowName)}
                      </div>
                      <div>
                        <h4 className="text-sm font-bold text-white">{window.windowName}</h4>
                        <span className="text-[10px] text-slate-400">{window.timeRange}</span>
                      </div>
                    </div>
                    {window.isBest && (
                      <span className="text-[10px] font-bold uppercase tracking-wider bg-amber-500/20 text-amber-300 border border-amber-500/40 px-2 py-0.5 rounded-full">
                        Peak Window
                      </span>
                    )}
                  </div>

                  <div className="mt-4">
                    <div className="flex items-baseline justify-between mb-1">
                      <span className="text-2xl font-black text-white">{window.completionRate}%</span>
                      <span className="text-xs text-slate-400">
                        {window.totalCompleted} / {window.totalScheduled} tasks
                      </span>
                    </div>
                    <div className="w-full bg-slate-800 rounded-full h-2 overflow-hidden border border-slate-700/80">
                      <div 
                        className={`h-2 rounded-full ${
                          window.isBest 
                            ? 'bg-gradient-to-r from-amber-500 to-emerald-400' 
                            : 'bg-sky-500'
                        }`}
                        style={{ width: `${window.completionRate}%` }}
                      />
                    </div>
                  </div>
                </div>
              ))}
            </div>
          </div>

          {/* Section C: Personalized Intelligence Insights Cards */}
          <div className="space-y-3">
            <div className="flex items-center justify-between">
              <div>
                <h3 className="text-sm font-bold text-white uppercase tracking-wider flex items-center space-x-2">
                  <Sparkles className="w-4 h-4 text-sky-400" />
                  <span>Personalized Behavioral Insights & Coaching</span>
                </h3>
                <p className="text-xs text-slate-400 mt-0.5">
                  Actionable takeaways generated from your actual consistency patterns
                </p>
              </div>
              <span className="text-xs bg-slate-700/60 text-slate-300 px-2.5 py-0.5 rounded-full font-mono">
                {data.insights.length} Insights
              </span>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-2 gap-3.5">
              {data.insights.map((insight) => {
                const style = getInsightStyle(insight.type);
                return (
                  <div
                    key={insight.id}
                    className={`p-4 rounded-xl border ${style.border} ${style.bg} backdrop-blur-sm flex flex-col justify-between space-y-3 shadow-md`}
                  >
                    <div>
                      <div className="flex items-center justify-between mb-2">
                        <div className="flex items-center space-x-2">
                          <div className={`p-1.5 rounded-lg border ${style.iconBg}`}>
                            {getInsightIcon(insight.icon)}
                          </div>
                          <h4 className="text-sm font-bold text-white">{insight.title}</h4>
                        </div>
                        <span className={`text-[10px] font-bold uppercase tracking-wider px-2 py-0.5 rounded-md border ${style.badge}`}>
                          {style.tag}
                        </span>
                      </div>
                      <p className="text-xs font-semibold text-slate-200 leading-relaxed">
                        {insight.message}
                      </p>
                    </div>

                    <div className="pt-2 border-t border-slate-700/40 text-[11px] text-slate-400 italic">
                      💡 {insight.explanation}
                    </div>
                  </div>
                );
              })}
            </div>
          </div>

          {/* Section D: Daily Productivity Progression Chart */}
          <div className="bg-slate-900/60 border border-slate-700/60 rounded-2xl p-5 space-y-4">
            <div className="flex items-center justify-between">
              <div>
                <h3 className="text-sm font-bold text-white uppercase tracking-wider flex items-center space-x-2">
                  <TrendingUp className="w-4 h-4 text-sky-400" />
                  <span>Daily Productivity Timeline</span>
                </h3>
                <p className="text-xs text-slate-400 mt-0.5">
                  Completion curve across the active {period.toLowerCase()} period
                </p>
              </div>
            </div>

            <div className="h-60 w-full">
              <ResponsiveContainer width="100%" height="100%">
                <AreaChart data={data.dailyTrends} margin={{ top: 10, right: 10, left: -20, bottom: 0 }}>
                  <defs>
                    <linearGradient id="productivityGrad" x1="0" y1="0" x2="0" y2="1">
                      <stop offset="5%" stopColor="#0ea5e9" stopOpacity={0.4}/>
                      <stop offset="95%" stopColor="#0ea5e9" stopOpacity={0.0}/>
                    </linearGradient>
                  </defs>
                  <CartesianGrid strokeDasharray="3 3" stroke="#334155" opacity={0.5} />
                  <XAxis 
                    dataKey="dayOfWeek" 
                    stroke="#94a3b8" 
                    tick={{ fontSize: 11 }}
                    tickLine={false}
                  />
                  <YAxis 
                    domain={[0, 100]} 
                    ticks={[0, 25, 50, 75, 100]} 
                    stroke="#94a3b8" 
                    tick={{ fontSize: 11 }}
                    tickLine={false}
                  />
                  <Tooltip content={<CustomChartTooltip />} />
                  <Area
                    type="monotone"
                    dataKey="completionRate"
                    stroke="#38bdf8"
                    strokeWidth={2.5}
                    fillOpacity={1}
                    fill="url(#productivityGrad)"
                    name="Completion %"
                  />
                </AreaChart>
              </ResponsiveContainer>
            </div>
          </div>

          {/* Section E: Mood & Energy Observed Association Card */}
          <div className="bg-slate-900/60 border border-slate-700/60 rounded-2xl p-5 flex flex-col md:flex-row items-center justify-between gap-5">
            <div className="space-y-1">
              <div className="flex items-center space-x-2 text-xs font-bold uppercase tracking-wider text-rose-400">
                <Smile className="w-4 h-4" />
                <span>Well-Being & Focus Association</span>
              </div>
              <h4 className="text-base font-bold text-white">Mood & Energy Alignment</h4>
              <p className="text-xs text-slate-300 leading-relaxed max-w-xl">
                {data.moodEnergyCorrelation.correlationInsight}
              </p>
            </div>

            <div className="flex items-center space-x-3 flex-shrink-0">
              <div className="bg-slate-800/80 border border-amber-500/30 px-3.5 py-2.5 rounded-xl text-center">
                <span className="text-[10px] text-slate-400 uppercase tracking-wider block">High Focus Energy</span>
                <span className="text-base font-bold text-amber-400">
                  {data.moodEnergyCorrelation.avgEnergyHighProductivityDays !== null ? `${data.moodEnergyCorrelation.avgEnergyHighProductivityDays}/10` : '—'}
                </span>
              </div>
              <div className="bg-slate-800/80 border border-sky-500/30 px-3.5 py-2.5 rounded-xl text-center">
                <span className="text-[10px] text-slate-400 uppercase tracking-wider block">Low Focus Energy</span>
                <span className="text-base font-bold text-sky-400">
                  {data.moodEnergyCorrelation.avgEnergyLowProductivityDays !== null ? `${data.moodEnergyCorrelation.avgEnergyLowProductivityDays}/10` : '—'}
                </span>
              </div>
            </div>
          </div>
        </>
      )}
    </div>
  );
}
