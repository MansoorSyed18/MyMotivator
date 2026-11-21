import React, { useState, useEffect } from 'react';
import api from '../services/api';
import MonthlyMoodAnalytics from '../components/MonthlyMoodAnalytics';
import ProductivityInsights from '../components/ProductivityInsights';
import { 
  BarChart, 
  Bar, 
  XAxis, 
  YAxis, 
  Tooltip, 
  ResponsiveContainer, 
  Legend, 
  LineChart, 
  Line, 
  CartesianGrid 
} from 'recharts';
import { 
  BarChart3, 
  TrendingUp, 
  Award, 
  AlertTriangle, 
  Calendar, 
  ChevronLeft, 
  ChevronRight, 
  Sparkles,
  CheckCircle2,
  XCircle
} from 'lucide-react';

const Analytics = () => {
  const [referenceDate, setReferenceDate] = useState(() => {
    return new Date().toLocaleDateString('en-CA', { timeZone: 'Asia/Kolkata' });
  });

  const [analytics, setAnalytics] = useState(null);
  const [loading, setLoading] = useState(true);

  const fetchAnalytics = async (date) => {
    try {
      setLoading(true);
      const res = await api.get(`/analytics/weekly?date=${date}`);
      setAnalytics(res.data);
    } catch (err) {
      console.error('Failed to load weekly analytics', err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchAnalytics(referenceDate);
  }, [referenceDate]);

  const changeWeekByDays = (days) => {
    const current = new Date(referenceDate);
    current.setDate(current.getDate() + days);
    setReferenceDate(current.toLocaleDateString('en-CA'));
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {/* Header */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4 bg-slate-800/80 backdrop-blur-md p-5 rounded-2xl border border-slate-700/60 shadow-xl">
        <div>
          <div className="flex items-center space-x-2 text-xs font-semibold uppercase tracking-wider text-sky-400">
            <BarChart3 className="w-3.5 h-3.5" />
            <span>Productivity & Performance Analytics</span>
          </div>
          <h1 className="text-2xl sm:text-3xl font-extrabold text-white mt-1">
            Weekly Performance Report
          </h1>
          {analytics && (
            <p className="text-slate-400 text-xs sm:text-sm mt-1 font-mono">
              Week of {analytics.startDate} to {analytics.endDate}
            </p>
          )}
        </div>

        {/* Week navigation */}
        <div className="flex items-center space-x-2">
          <div className="flex items-center bg-slate-900 rounded-xl border border-slate-700 p-1">
            <button
              onClick={() => changeWeekByDays(-7)}
              className="p-2 text-slate-400 hover:text-white hover:bg-slate-800 rounded-lg transition-colors"
              title="Previous week"
            >
              <ChevronLeft className="w-4 h-4" />
            </button>
            <span className="text-xs font-medium text-slate-300 px-3">
              Switch Week
            </span>
            <button
              onClick={() => changeWeekByDays(7)}
              className="p-2 text-slate-400 hover:text-white hover:bg-slate-800 rounded-lg transition-colors"
              title="Next week"
            >
              <ChevronRight className="w-4 h-4" />
            </button>
          </div>
        </div>
      </div>

      {loading ? (
        <div className="p-16 text-center text-slate-400">
          <div className="w-8 h-8 border-4 border-sky-500 border-t-transparent rounded-full animate-spin mx-auto mb-3" />
          <p className="text-sm">Calculating weekly statistics...</p>
        </div>
      ) : (
        <>
          {/* Personalized Smart Feedback Banner */}
          {analytics?.personalizedFeedback && (
            <div className="bg-gradient-to-r from-sky-950/50 via-indigo-950/40 to-slate-900/80 border border-sky-500/30 rounded-2xl p-6 shadow-xl relative overflow-hidden">
              <div className="flex items-start space-x-4">
                <div className="w-10 h-10 rounded-xl bg-sky-500/20 border border-sky-500/40 flex items-center justify-center text-sky-400 flex-shrink-0 mt-0.5">
                  <Sparkles className="w-5 h-5" />
                </div>
                <div>
                  <h3 className="text-sm font-bold text-sky-400 uppercase tracking-wider">
                    Personalized AI Productivity Feedback
                  </h3>
                  <p className="text-sm sm:text-base text-slate-200 mt-1.5 leading-relaxed">
                    {analytics.personalizedFeedback}
                  </p>
                </div>
              </div>
            </div>
          )}

          {/* KPI Metrics */}
          <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
            {/* Completion Rate */}
            <div className="bg-slate-800/60 backdrop-blur-md border border-sky-500/30 p-5 rounded-2xl">
              <div className="flex items-center justify-between">
                <p className="text-xs font-medium text-slate-400 uppercase tracking-wider">Weekly Rate</p>
                <TrendingUp className="w-4 h-4 text-sky-400" />
              </div>
              <h3 className="text-3xl font-black text-white mt-2">
                {analytics?.overallCompletionRate ?? 0}%
              </h3>
              <p className="text-[11px] text-slate-400 mt-1">
                {analytics?.completedTasks ?? 0} completed of {analytics?.totalTasks ?? 0} tasks
              </p>
            </div>

            {/* Most Productive Day */}
            <div className="bg-slate-800/60 backdrop-blur-md border border-emerald-500/20 p-5 rounded-2xl">
              <div className="flex items-center justify-between">
                <p className="text-xs font-medium text-emerald-400 uppercase tracking-wider">Most Productive</p>
                <Award className="w-4 h-4 text-emerald-400" />
              </div>
              <h3 className="text-xl font-extrabold text-emerald-400 mt-2 truncate">
                {analytics?.mostProductiveDay ?? 'N/A'}
              </h3>
              <p className="text-[11px] text-slate-400 mt-1">Peak task completion day</p>
            </div>

            {/* Least Productive Day */}
            <div className="bg-slate-800/60 backdrop-blur-md border border-amber-500/20 p-5 rounded-2xl">
              <div className="flex items-center justify-between">
                <p className="text-xs font-medium text-amber-400 uppercase tracking-wider">Least Productive</p>
                <AlertTriangle className="w-4 h-4 text-amber-400" />
              </div>
              <h3 className="text-xl font-extrabold text-amber-400 mt-2 truncate">
                {analytics?.leastProductiveDay ?? 'N/A'}
              </h3>
              <p className="text-[11px] text-slate-400 mt-1">Area for schedule adjustment</p>
            </div>

            {/* Missed Tasks */}
            <div className="bg-slate-800/60 backdrop-blur-md border border-rose-500/20 p-5 rounded-2xl">
              <div className="flex items-center justify-between">
                <p className="text-xs font-medium text-rose-400 uppercase tracking-wider">Missed Tasks</p>
                <XCircle className="w-4 h-4 text-rose-400" />
              </div>
              <h3 className="text-3xl font-black text-rose-400 mt-2">
                {analytics?.missedTasks ?? 0}
              </h3>
              <p className="text-[11px] text-slate-400 mt-1">Notifications dispatched</p>
            </div>
          </div>

          {/* Charts Row */}
          <div className="grid grid-cols-1 lg:grid-cols-2 gap-8">
            {/* Daily Completed vs Missed Bar Chart */}
            <div className="bg-slate-800/70 backdrop-blur-md p-6 rounded-2xl border border-slate-700/60 shadow-xl space-y-4">
              <h3 className="text-base font-bold text-white flex items-center space-x-2">
                <BarChart3 className="w-4 h-4 text-sky-400" />
                <span>Daily Task Breakdown</span>
              </h3>
              <div className="h-72 w-full">
                <ResponsiveContainer width="100%" height="100%">
                  <BarChart data={analytics?.dailyStats || []}>
                    <CartesianGrid strokeDasharray="3 3" stroke="#334155" />
                    <XAxis dataKey="dayOfWeek" stroke="#94a3b8" textAnchor="middle" />
                    <YAxis stroke="#94a3b8" />
                    <Tooltip 
                      contentStyle={{ backgroundColor: '#0f172a', borderColor: '#334155', borderRadius: '12px' }}
                      itemStyle={{ fontSize: '12px' }}
                    />
                    <Legend wrapperStyle={{ fontSize: '12px', paddingTop: '10px' }} />
                    <Bar dataKey="completed" name="Completed" fill="#10b981" radius={[4, 4, 0, 0]} />
                    <Bar dataKey="missed" name="Missed" fill="#f43f5e" radius={[4, 4, 0, 0]} />
                  </BarChart>
                </ResponsiveContainer>
              </div>
            </div>

            {/* Daily Productivity Completion Rate Line Chart */}
            <div className="bg-slate-800/70 backdrop-blur-md p-6 rounded-2xl border border-slate-700/60 shadow-xl space-y-4">
              <h3 className="text-base font-bold text-white flex items-center space-x-2">
                <TrendingUp className="w-4 h-4 text-indigo-400" />
                <span>Completion Percentage Trend (%)</span>
              </h3>
              <div className="h-72 w-full">
                <ResponsiveContainer width="100%" height="100%">
                  <LineChart data={analytics?.dailyStats || []}>
                    <CartesianGrid strokeDasharray="3 3" stroke="#334155" />
                    <XAxis dataKey="dayOfWeek" stroke="#94a3b8" />
                    <YAxis domain={[0, 100]} stroke="#94a3b8" />
                    <Tooltip 
                      contentStyle={{ backgroundColor: '#0f172a', borderColor: '#334155', borderRadius: '12px' }}
                      itemStyle={{ fontSize: '12px' }}
                    />
                    <Line 
                      type="monotone" 
                      dataKey="rate" 
                      name="Completion Rate (%)" 
                      stroke="#38bdf8" 
                      strokeWidth={3} 
                      dot={{ r: 5, fill: '#0284c7' }} 
                    />
                  </LineChart>
                </ResponsiveContainer>
              </div>
            </div>
          </div>

          {/* Activity Category Breakdown */}
          {analytics?.categoryStats && Object.keys(analytics.categoryStats).length > 0 && (
            <div className="bg-slate-800/70 backdrop-blur-md p-6 rounded-2xl border border-slate-700/60 shadow-xl space-y-4">
              <h3 className="text-base font-bold text-white">Performance by Category</h3>
              <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
                {Object.entries(analytics.categoryStats).map(([cat, stat]) => (
                  <div key={cat} className="p-4 rounded-xl bg-slate-900/60 border border-slate-700/60">
                    <div className="flex items-center justify-between mb-2">
                      <span className="text-xs font-bold text-slate-300 uppercase tracking-wider">{cat}</span>
                      <span className="text-xs font-mono font-bold text-sky-400">{stat.rate}%</span>
                    </div>
                    <div className="w-full bg-slate-800 rounded-full h-2 overflow-hidden mb-2">
                      <div 
                        className="bg-gradient-to-r from-sky-500 to-emerald-400 h-2 rounded-full"
                        style={{ width: `${stat.rate}%` }}
                      />
                    </div>
                    <p className="text-[11px] text-slate-400">
                      {stat.completed} of {stat.total} completed
                    </p>
                  </div>
                ))}
              </div>
            </div>
          )}

          {/* Personalized Productivity Intelligence Engine */}
          <ProductivityInsights />

          {/* Habitfy-inspired Monthly Mood & Energy Trends */}
          <MonthlyMoodAnalytics />
        </>
      )}
    </div>
  );
};

export default Analytics;
