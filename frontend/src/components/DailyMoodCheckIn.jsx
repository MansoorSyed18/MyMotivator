import React, { useState, useEffect } from 'react';
import api from '../services/api';
import { Smile, Zap, MessageSquare, Check, Sparkles, RefreshCw, Heart } from 'lucide-react';

const MOOD_LABELS = {
  1: '1 - Depleted', 2: '2 - Very Low', 3: '3 - Down', 4: '4 - Subdued', 5: '5 - Neutral',
  6: '6 - Pleasant', 7: '7 - Good', 8: '8 - Happy', 9: '9 - Joyful', 10: '10 - Thriving',
};
const ENERGY_LABELS = {
  1: '1 - Exhausted', 2: '2 - Drained', 3: '3 - Sluggish', 4: '4 - Low', 5: '5 - Steady',
  6: '6 - Active', 7: '7 - Energetic', 8: '8 - High', 9: '9 - Very High', 10: '10 - Peak',
};

export default function DailyMoodCheckIn({ onCheckInSaved }) {
  const [moodScore, setMoodScore] = useState(7);
  const [energyScore, setEnergyScore] = useState(7);
  const [notes, setNotes] = useState('');
  const [existingCheckIn, setExistingCheckIn] = useState(null);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [saveSuccess, setSaveSuccess] = useState(false);

  useEffect(() => {
    const fetchToday = async () => {
      try {
        setLoading(true);
        const res = await api.get('/mood/today');
        if (res.data) {
          setExistingCheckIn(res.data);
          setMoodScore(res.data.moodScore);
          setEnergyScore(res.data.energyScore);
          setNotes(res.data.notes || '');
        }
      } catch (err) {
        console.error('Failed to load today mood check-in', err);
      } finally {
        setLoading(false);
      }
    };
    fetchToday();
  }, []);

  const handleSave = async (e) => {
    e.preventDefault();
    try {
      setSaving(true);
      const res = await api.post('/mood', { moodScore, energyScore, notes });
      setExistingCheckIn(res.data);
      setSaveSuccess(true);
      if (onCheckInSaved) onCheckInSaved(res.data);
      setTimeout(() => setSaveSuccess(false), 3000);
    } catch (err) {
      console.error('Failed to save mood check-in', err);
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="lg-card p-5 sm:p-6 space-y-5">
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-3 pb-4 border-b border-borderSoft">
        <div className="flex items-center gap-3">
          <div className="w-9 h-9 rounded-xl bg-lavender-soft border border-lavender-border flex items-center justify-center text-lavender">
            <Heart className="w-4 h-4" />
          </div>
          <div>
            <h2 className="text-sm font-bold text-ink">Daily Mood & Energy Check-in</h2>
            <p className="text-xs text-ink-muted">Optional wellbeing log (kept separate from task completion rate)</p>
          </div>
        </div>

        {existingCheckIn ? (
          <span className="inline-flex items-center gap-1.5 px-3 py-1 rounded-full text-xs font-semibold bg-success-soft border border-success-border text-success self-start sm:self-auto">
            <Check className="w-3.5 h-3.5" />
            <span>Logged today ({existingCheckIn.moodScore}/10 • {existingCheckIn.energyScore}/10)</span>
          </span>
        ) : (
          <span className="inline-flex items-center gap-1.5 px-3 py-1 rounded-full text-xs font-semibold bg-warning-soft border border-warning-border text-warning self-start sm:self-auto">
            <Sparkles className="w-3.5 h-3.5" />
            <span>Pending check-in</span>
          </span>
        )}
      </div>

      {loading ? (
        <div className="py-6 text-center text-ink-muted text-xs flex items-center justify-center gap-2">
          <RefreshCw className="w-4 h-4 animate-spin text-accent" />
          Loading check-in...
        </div>
      ) : (
        <form onSubmit={handleSave} className="space-y-5">
          {/* Mood */}
          <div>
            <div className="flex items-center justify-between text-xs font-semibold mb-2">
              <span className="text-ink-secondary inline-flex items-center gap-1.5">
                <Smile className="w-4 h-4 text-warning" />
                Mood Rating
              </span>
              <span className="text-warning font-bold bg-warning-soft px-2.5 py-0.5 rounded-lg border border-warning-border">
                {MOOD_LABELS[moodScore]}
              </span>
            </div>
            <div className="grid grid-cols-5 sm:grid-cols-10 gap-1.5">
              {[1, 2, 3, 4, 5, 6, 7, 8, 9, 10].map((score) => (
                <button
                  type="button"
                  key={score}
                  onClick={() => setMoodScore(score)}
                  className={`h-10 rounded-xl text-xs font-bold border transition-all ${
                    moodScore === score
                      ? 'bg-warning text-white border-warning shadow-sm'
                      : 'bg-subtle/70 hover:bg-subtle text-ink-secondary border-borderSoft'
                  }`}
                >
                  {score}
                </button>
              ))}
            </div>
          </div>

          {/* Energy */}
          <div>
            <div className="flex items-center justify-between text-xs font-semibold mb-2">
              <span className="text-ink-secondary inline-flex items-center gap-1.5">
                <Zap className="w-4 h-4 text-accent" />
                Energy Level
              </span>
              <span className="text-accent font-bold bg-accent-soft px-2.5 py-0.5 rounded-lg border border-accent-border">
                {ENERGY_LABELS[energyScore]}
              </span>
            </div>
            <div className="grid grid-cols-5 sm:grid-cols-10 gap-1.5">
              {[1, 2, 3, 4, 5, 6, 7, 8, 9, 10].map((score) => (
                <button
                  type="button"
                  key={score}
                  onClick={() => setEnergyScore(score)}
                  className={`h-10 rounded-xl text-xs font-bold border transition-all ${
                    energyScore === score
                      ? 'bg-accent text-white border-accent shadow-sm'
                      : 'bg-subtle/70 hover:bg-subtle text-ink-secondary border-borderSoft'
                  }`}
                >
                  {score}
                </button>
              ))}
            </div>
          </div>

          {/* Notes */}
          <div>
            <label className="lg-label inline-flex items-center gap-1.5">
              <MessageSquare className="w-3.5 h-3.5 text-ink-muted" />
              <span>Personal Reflection (Optional)</span>
            </label>
            <textarea
              rows="2"
              value={notes}
              onChange={(e) => setNotes(e.target.value)}
              placeholder="How are you feeling today? Any wins or obstacles..."
              maxLength={1000}
              className="lg-input resize-none text-xs"
            />
          </div>

          <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3 pt-1">
            <span className="text-[11px] text-ink-muted">
              {existingCheckIn ? "Updating replaces today's entry without duplicates." : 'One check-in per day.'}
            </span>
            <div className="flex items-center gap-3">
              {saveSuccess && (
                <span className="text-xs font-semibold text-success inline-flex items-center gap-1">
                  <Check className="w-4 h-4" /> Saved
                </span>
              )}
              <button type="submit" disabled={saving} className="lg-btn-primary">
                {saving ? <RefreshCw className="w-3.5 h-3.5 animate-spin" /> : <Check className="w-3.5 h-3.5" />}
                <span>{saving ? 'Saving...' : existingCheckIn ? 'Update Check-in' : 'Save Check-in'}</span>
              </button>
            </div>
          </div>
        </form>
      )}
    </div>
  );
}
