import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import api from '../services/api';
import StreakHeatmap from '../components/StreakHeatmap';
import DailyMoodCheckIn from '../components/DailyMoodCheckIn';
import LiveClock from '../components/LiveClock';
import { 
  CheckCircle2, 
  Clock, 
  AlertTriangle, 
  XCircle, 
  TrendingUp, 
  Plus, 
  Calendar, 
  ChevronLeft, 
  ChevronRight, 
  Sparkles, 
  CalendarDays,
  ArrowRight
} from 'lucide-react';

export default function Dashboard() {
  const [selectedDate, setSelectedDate] = useState(() => {
    return new Date().toLocaleDateString('en-CA', { timeZone: 'Asia/Kolkata' });
  });

  const [summary, setSummary] = useState(null);
  const [loading, setLoading] = useState(true);
  const [streakData, setStreakData] = useState(null);
  const [loadingStreak, setLoadingStreak] = useState(true);

  const fetchStreak = async () => {
    try {
      setLoadingStreak(true);
      const res = await api.get('/streaks');
      setStreakData(res.data);
    } catch (err) {
      console.error('Failed to fetch streak data', err);
    } finally {
      setLoadingStreak(false);
    }
  };

  const fetchDashboard = async (date) => {
    try {
      setLoading(true);
      const res = await api.get(`/dashboard?date=${date}`);
      setSummary(res.data);
    } catch (err) {
      console.error('Failed to fetch dashboard data', err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchDashboard(selectedDate);
    fetchStreak();
  }, [selectedDate]);

  const changeDateByDays = (days) => {
    const current = new Date(selectedDate);
    current.setDate(current.getDate() + days);
    setSelectedDate(current.toLocaleDateString('en-CA'));
  };

  const isToday = () => {
    const today = new Date().toLocaleDateString('en-CA', { timeZone: 'Asia/Kolkata' });
    return selectedDate === today;
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {/* Date Header, Quick Navigation & Live Digital/Analog Clock */}
      <div className="flex flex-col lg:flex-row lg:items-center lg:justify-between gap-4 bg-slate-800/80 backdrop-blur-md p-5 rounded-2xl border border-slate-700/60 shadow-xl">
        <div>
          <div className="flex items-center space-x-2 text-xs font-semibold uppercase tracking-wider text-sky-400">
            <Calendar className="w-3.5 h-3.5" />
            <span>Productivity Dashboard (Asia/Kolkata)</span>
          </div>
          <h1 className="text-2xl sm:text-3xl font-extrabold text-white mt-1">
            {new Date(selectedDate + 'T00:00:00').toLocaleDateString('en-US', {
              weekday: 'long',
              month: 'short',
              day: 'numeric',
              year: 'numeric'
            })}
          </h1>
        </div>

        {/* Right side: Date Selector & Live Clock */}
        <div className="flex flex-wrap items-center gap-3">
          <div className="flex items-center bg-slate-900 rounded-xl border border-slate-700 p-1">
            <button
              onClick={() => changeDateByDays(-1)}
              className="p-2 text-slate-400 hover:text-white hover:bg-slate-800 rounded-lg transition-colors"
              title="Previous day"
            >
              <ChevronLeft className="w-4 h-4" />
            </button>
            <input
              type="date"
              value={selectedDate}
              onChange={(e) => setSelectedDate(e.target.value)}
              className="bg-transparent text-slate-200 text-xs font-medium px-2 py-1 focus:outline-none"
            />
            <button
              onClick={() => changeDateByDays(1)}
              className="p-2 text-slate-400 hover:text-white hover:bg-slate-800 rounded-lg transition-colors"
              title="Next day"
            >
              <ChevronRight className="w-4 h-4" />
            </button>
          </div>

          {!isToday() && (
            <button
              onClick={() => setSelectedDate(new Date().toLocaleDateString('en-CA', { timeZone: 'Asia/Kolkata' }))}
              className="px-3 py-2 bg-sky-500/20 hover:bg-sky-500/30 text-sky-300 text-xs font-semibold rounded-xl border border-sky-500/30 transition-colors"
            >
              Jump to Today
            </button>
          )}

          {/* Live Digital & Analog Clock in Asia/Kolkata */}
          <LiveClock />
        </div>
      </div>

      {/* Top Productivity Overview Metric Cards */}
      <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
        {/* Total Scheduled */}
        <div className="bg-slate-800/80 backdrop-blur-md border border-slate-700/60 p-5 rounded-2xl flex items-center justify-between">
          <div>
            <p className="text-xs font-medium text-slate-400 uppercase tracking-wider">Scheduled</p>
            <h3 className="text-3xl font-extrabold text-white mt-1">{summary?.totalActivities ?? 0}</h3>
          </div>
          <div className="w-12 h-12 rounded-xl bg-sky-500/10 border border-sky-500/30 flex items-center justify-center text-sky-400">
            <Clock className="w-6 h-6" />
          </div>
        </div>

        {/* Completed */}
        <div className="bg-slate-800/80 backdrop-blur-md border border-slate-700/60 p-5 rounded-2xl flex items-center justify-between">
          <div>
            <p className="text-xs font-medium text-emerald-400 uppercase tracking-wider">Completed</p>
            <h3 className="text-3xl font-extrabold text-emerald-400 mt-1">{summary?.completedActivities ?? 0}</h3>
          </div>
          <div className="w-12 h-12 rounded-xl bg-emerald-500/10 border border-emerald-500/30 flex items-center justify-center text-emerald-400">
            <CheckCircle2 className="w-6 h-6" />
          </div>
        </div>

        {/* Missed */}
        <div className="bg-slate-800/80 backdrop-blur-md border border-slate-700/60 p-5 rounded-2xl flex items-center justify-between">
          <div>
            <p className="text-xs font-medium text-rose-400 uppercase tracking-wider">Missed</p>
            <h3 className="text-3xl font-extrabold text-rose-400 mt-1">{summary?.missedActivities ?? 0}</h3>
          </div>
          <div className="w-12 h-12 rounded-xl bg-rose-500/10 border border-rose-500/30 flex items-center justify-center text-rose-400">
            <XCircle className="w-6 h-6" />
          </div>
        </div>

        {/* Completion % */}
        <div className="col-span-2 lg:col-span-1 bg-gradient-to-br from-slate-800/90 to-sky-950/40 backdrop-blur-md border border-sky-500/30 p-5 rounded-2xl flex flex-col justify-between">
          <div className="flex items-center justify-between">
            <p className="text-xs font-semibold text-sky-400 uppercase tracking-wider">Completion Rate</p>
            <TrendingUp className="w-5 h-5 text-sky-400" />
          </div>
          <div className="mt-2">
            <h3 className="text-3xl font-black text-white">{summary?.completionPercentage ?? 0}%</h3>
            <div className="w-full bg-slate-900 rounded-full h-2 mt-2.5 overflow-hidden border border-slate-700">
              <div 
                className="bg-gradient-to-r from-sky-500 to-emerald-400 h-2 rounded-full transition-all duration-500"
                style={{ width: `${summary?.completionPercentage ?? 0}%` }}
              />
            </div>
          </div>
        </div>
      </div>

      {/* Today's Schedule Shortcut & Quick Navigation to Activities Page */}
      <div className="bg-gradient-to-r from-slate-800/90 via-sky-950/20 to-slate-800/90 border border-sky-500/30 rounded-2xl p-6 shadow-xl flex flex-col md:flex-row md:items-center justify-between gap-5">
        <div className="space-y-1.5">
          <div className="flex items-center space-x-2 text-xs font-bold text-sky-400 uppercase tracking-wider">
            <CalendarDays className="w-4 h-4" />
            <span>Today's Execution Schedule</span>
          </div>
          <h2 className="text-xl font-black text-white">
            {summary?.totalActivities ?? 0} Activities Scheduled Today
          </h2>
          <p className="text-xs text-slate-400 max-w-xl leading-relaxed">
            {summary?.completedActivities ?? 0} completed, {summary?.pendingActivities ?? 0} pending, and {summary?.missedActivities ?? 0} missed. Open the dedicated Activities workspace to mark completions, record reflection notes, and view the 7-day upcoming forecast.
          </p>
        </div>

        <div className="flex items-center space-x-3 flex-shrink-0">
          <Link
            to="/activities"
            className="flex items-center space-x-2 px-5 py-3 bg-gradient-to-r from-sky-500 to-indigo-600 hover:from-sky-400 hover:to-indigo-500 text-white text-xs font-bold rounded-xl shadow-lg shadow-sky-500/25 transition-all group"
          >
            <span>Open Activities Workspace</span>
            <ArrowRight className="w-4 h-4 group-hover:translate-x-0.5 transition-transform" />
          </Link>
        </div>
      </div>

      {/* Day Streak & 35-Day Consistency Heatmap */}
      <StreakHeatmap
        streakData={streakData}
        loading={loadingStreak}
        onDateSelect={(d) => setSelectedDate(d)}
        selectedDate={selectedDate}
      />

      {/* Daily Mood & Energy Check-in */}
      <DailyMoodCheckIn />
    </div>
  );
}
