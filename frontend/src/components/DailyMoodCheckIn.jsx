import React, { useState, useEffect } from 'react';
import api from '../services/api';
import { Smile, Zap, MessageSquare, Check, Sparkles, RefreshCw, Heart } from 'lucide-react';

const MOOD_LABELS = {
  1: '1 - Depleted 😞',
  2: '2 - Very Low 🙁',
  3: '3 - Down 😐',
  4: '4 - Subdued 😶',
  5: '5 - Balanced / Neutral 🙂',
  6: '6 - Pleasant 😊',
  7: '7 - Good / Positive 😄',
  8: '8 - Happy / Uplifted 😁',
  9: '9 - Joyful / Thriving 🤩',
  10: '10 - Euphoric / Peak Vitality 🥳'
};

const ENERGY_LABELS = {
  1: '1 - Exhausted 🪫',
  2: '2 - Drained 😴',
  3: '3 - Sluggish 🥱',
  4: '4 - Low Energy 💤',
  5: '5 - Moderate / Steady ⚡',
  6: '6 - Active 🔋',
  7: '7 - Energetic 🚀',
  8: '8 - High Energy 🔥',
  9: '9 - Electrified ⚡⚡',
  10: '10 - Peak Energy & Vitality 💥'
};

export default function DailyMoodCheckIn({ onCheckInSaved }) {
  const [moodScore, setMoodScore] = useState(7);
  const [energyScore, setEnergyScore] = useState(7);
  const [notes, setNotes] = useState('');
  const [existingCheckIn, setExistingCheckIn] = useState(null);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [saveSuccess, setSaveSuccess] = useState(false);

  const fetchTodayCheckIn = async () => {
    try {
      setLoading(true);
      const res = await api.get('/mood/today');
      if (res.data) {
        setExistingCheckIn(res.data);
        setMoodScore(res.data.moodScore);
        setEnergyScore(res.data.energyScore);
        setNotes(res.data.notes || '');
      } else {
        setExistingCheckIn(null);
      }
    } catch (err) {
      console.error('Failed to load today mood check-in', err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchTodayCheckIn();
  }, []);

  const handleSave = async (e) => {
    e.preventDefault();
    try {
      setSaving(true);
      const res = await api.post('/mood', {
        moodScore,
        energyScore,
        notes
      });
      setExistingCheckIn(res.data);
      setSaveSuccess(true);
      if (onCheckInSaved) {
        onCheckInSaved(res.data);
      }
      setTimeout(() => setSaveSuccess(false), 3000);
    } catch (err) {
      console.error('Failed to save mood check-in', err);
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="bg-slate-800/75 backdrop-blur-md border border-slate-700/60 rounded-2xl p-6 shadow-xl relative overflow-hidden">
      {/* Background ambient lighting */}
      <div className="absolute top-0 right-0 w-64 h-64 bg-gradient-to-bl from-rose-500/10 via-amber-500/5 to-transparent rounded-full blur-3xl pointer-events-none" />

      {/* Header */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-3 pb-4 border-b border-slate-700/60">
        <div className="flex items-center space-x-2.5">
          <div className="w-9 h-9 rounded-xl bg-gradient-to-tr from-rose-500 to-amber-500 flex items-center justify-center text-white shadow-lg shadow-rose-500/20">
            <Heart className="w-5 h-5 fill-rose-200 text-rose-200" />
          </div>
          <div>
            <div className="flex items-center space-x-2">
              <h2 className="text-sm font-bold uppercase tracking-wider text-white">Daily Mood & Energy Check-in</h2>
              <span className="text-xs bg-slate-700/60 text-slate-300 px-2 py-0.5 rounded-full font-medium">Asia/Kolkata</span>
            </div>
            <p className="text-xs text-slate-400 mt-0.5">Track your daily emotional well-being and energy rhythm</p>
          </div>
        </div>

        {/* Completion status pill */}
        <div>
          {existingCheckIn ? (
            <span className="inline-flex items-center space-x-1.5 px-3 py-1 rounded-full text-xs font-semibold bg-emerald-500/15 border border-emerald-500/30 text-emerald-400">
              <Check className="w-3.5 h-3.5" />
              <span>Checked in today (Mood: {existingCheckIn.moodScore}/10 • Energy: {existingCheckIn.energyScore}/10)</span>
            </span>
          ) : (
            <span className="inline-flex items-center space-x-1.5 px-3 py-1 rounded-full text-xs font-semibold bg-amber-500/15 border border-amber-500/30 text-amber-400">
              <Sparkles className="w-3.5 h-3.5" />
              <span>Pending Today's Check-in</span>
            </span>
          )}
        </div>
      </div>

      {loading ? (
        <div className="py-8 text-center text-slate-400 text-xs">
          <RefreshCw className="w-5 h-5 animate-spin mx-auto mb-2 text-sky-400" />
          <span>Loading check-in...</span>
        </div>
      ) : (
        <form onSubmit={handleSave} className="mt-5 space-y-5">
          {/* Mood Rating Selector */}
          <div>
            <div className="flex items-center justify-between text-xs font-semibold mb-2">
              <span className="text-slate-300 flex items-center space-x-1.5">
                <Smile className="w-4 h-4 text-amber-400" />
                <span>Mood Rating (1 to 10)</span>
              </span>
              <span className="text-amber-400 font-bold bg-amber-500/10 px-2.5 py-0.5 rounded-lg border border-amber-500/20">
                {MOOD_LABELS[moodScore]}
              </span>
            </div>

            <div className="grid grid-cols-5 sm:grid-cols-10 gap-1.5">
              {[1, 2, 3, 4, 5, 6, 7, 8, 9, 10].map((score) => {
                const isSelected = moodScore === score;
                return (
                  <button
                    type="button"
                    key={score}
                    onClick={() => setMoodScore(score)}
                    className={`h-11 rounded-xl text-xs font-bold transition-all duration-200 border flex flex-col items-center justify-center ${
                      isSelected
                        ? 'bg-gradient-to-b from-amber-500 to-orange-600 text-white border-amber-400 shadow-lg shadow-amber-500/30 scale-105 z-10'
                        : 'bg-slate-900/60 hover:bg-slate-800 text-slate-400 border-slate-700/60 hover:text-white'
                    }`}
                  >
                    <span className="text-sm leading-none">{score}</span>
                    <span className="text-[10px] opacity-75 leading-none mt-0.5">
                      {score <= 2 ? '😞' : score <= 4 ? '🙁' : score <= 6 ? '🙂' : score <= 8 ? '😊' : '🤩'}
                    </span>
                  </button>
                );
              })}
            </div>
          </div>

          {/* Energy Level Selector */}
          <div>
            <div className="flex items-center justify-between text-xs font-semibold mb-2">
              <span className="text-slate-300 flex items-center space-x-1.5">
                <Zap className="w-4 h-4 text-sky-400" />
                <span>Energy Level (1 to 10)</span>
              </span>
              <span className="text-sky-400 font-bold bg-sky-500/10 px-2.5 py-0.5 rounded-lg border border-sky-500/20">
                {ENERGY_LABELS[energyScore]}
              </span>
            </div>

            <div className="grid grid-cols-5 sm:grid-cols-10 gap-1.5">
              {[1, 2, 3, 4, 5, 6, 7, 8, 9, 10].map((score) => {
                const isSelected = energyScore === score;
                return (
                  <button
                    type="button"
                    key={score}
                    onClick={() => setEnergyScore(score)}
                    className={`h-11 rounded-xl text-xs font-bold transition-all duration-200 border flex flex-col items-center justify-center ${
                      isSelected
                        ? 'bg-gradient-to-b from-sky-500 to-indigo-600 text-white border-sky-400 shadow-lg shadow-sky-500/30 scale-105 z-10'
                        : 'bg-slate-900/60 hover:bg-slate-800 text-slate-400 border-slate-700/60 hover:text-white'
                    }`}
                  >
                    <span className="text-sm leading-none">{score}</span>
                    <span className="text-[10px] opacity-75 leading-none mt-0.5">
                      {score <= 2 ? '🪫' : score <= 4 ? '💤' : score <= 6 ? '⚡' : score <= 8 ? '🔋' : '💥'}
                    </span>
                  </button>
                );
              })}
            </div>
          </div>

          {/* Optional Reflection Note */}
          <div>
            <label className="block text-xs font-semibold text-slate-300 mb-1.5 flex items-center space-x-1.5">
              <MessageSquare className="w-3.5 h-3.5 text-slate-400" />
              <span>Personal Reflection or Note (Optional)</span>
            </label>
            <textarea
              rows="2"
              value={notes}
              onChange={(e) => setNotes(e.target.value)}
              placeholder="How are you feeling today? Any specific wins, obstacles, or mindset notes..."
              maxLength={1000}
              className="w-full bg-slate-900/80 border border-slate-700 rounded-xl px-3.5 py-2.5 text-xs text-slate-200 placeholder-slate-500 focus:outline-none focus:border-sky-500 focus:ring-1 focus:ring-sky-500 transition-colors resize-none"
            />
          </div>

          {/* Actions */}
          <div className="flex flex-col sm:flex-row items-center justify-between gap-3 pt-2">
            <span className="text-[11px] text-slate-400">
              {existingCheckIn ? 'Updating will overwrite today\'s scores without creating duplicates.' : 'One check-in per day. You can update your score at any time.'}
            </span>

            <div className="flex items-center space-x-3 w-full sm:w-auto">
              {saveSuccess && (
                <span className="text-xs font-bold text-emerald-400 flex items-center space-x-1 animate-fadeIn">
                  <Check className="w-4 h-4" />
                  <span>Check-in saved!</span>
                </span>
              )}

              <button
                type="submit"
                disabled={saving}
                className="w-full sm:w-auto px-5 py-2.5 bg-gradient-to-r from-rose-500 via-amber-500 to-sky-500 hover:from-rose-400 hover:to-sky-400 text-white text-xs font-bold rounded-xl shadow-lg shadow-amber-500/20 transition-all flex items-center justify-center space-x-2"
              >
                {saving ? (
                  <>
                    <RefreshCw className="w-3.5 h-3.5 animate-spin" />
                    <span>Saving...</span>
                  </>
                ) : (
                  <>
                    <Sparkles className="w-3.5 h-3.5" />
                    <span>{existingCheckIn ? 'Update Today\'s Check-in' : 'Record Today\'s Check-in'}</span>
                  </>
                )}
              </button>
            </div>
          </div>
        </form>
      )}
    </div>
  );
}
