import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { isNativeAndroid, isBackendUrlConfigured, getApiBaseUrl } from '../services/api';
import { CheckCircle2, Lock, Mail, ArrowRight, AlertCircle, Server } from 'lucide-react';

export default function Login() {
  const [usernameOrEmail, setUsernameOrEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const { login } = useAuth();
  const navigate = useNavigate();
  const onAndroid = isNativeAndroid();
  const serverConfigured = isBackendUrlConfigured();
  const currentServerUrl = getApiBaseUrl();

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!usernameOrEmail.trim() || !password) {
      setError('Please fill in all fields');
      return;
    }

    try {
      setError('');
      setSubmitting(true);
      await login(usernameOrEmail, password);
      navigate('/');
    } catch (err) {
      console.error(err);
      setError(err.response?.data?.message || 'Login failed. Please verify your credentials.');
    } finally {
      setSubmitting(false);
    }
  };

  const handleQuickDemo = () => {
    setUsernameOrEmail('demo_user');
    setPassword('Demo@1234');
  };

  return (
    <div className="min-h-screen flex items-center justify-center px-4 py-12 bg-canvas">
      <div className="max-w-md w-full space-y-6">
        <div className="text-center space-y-2">
          <div className="inline-flex items-center justify-center w-12 h-12 rounded-2xl bg-gradient-to-tr from-accent to-mist shadow-card text-white">
            <CheckCircle2 className="w-7 h-7" />
          </div>
          <h1 className="text-2xl font-bold text-ink tracking-tight">Welcome to MyMotivator</h1>
          <p className="text-ink-muted text-sm">Sign in to manage your schedules, activities, and progress</p>
        </div>

        {onAndroid && (
          <div
            className={`p-3 rounded-xl border text-xs flex items-center justify-between gap-2 ${
              serverConfigured
                ? 'bg-surface border-borderSoft text-ink-secondary'
                : 'bg-warning-soft border-warning-border text-ink'
            }`}
          >
            <div className="flex items-center gap-2 min-w-0">
              <Server className="w-4 h-4 text-accent flex-shrink-0" />
              <span className="truncate font-mono text-[11px]">
                {serverConfigured ? currentServerUrl : 'Backend server URL not configured'}
              </span>
            </div>
            <Link to="/settings" className="lg-btn-secondary py-1 px-2.5 text-[11px] flex-shrink-0">
              {serverConfigured ? 'Server' : 'Configure'}
            </Link>
          </div>
        )}

        <div className="lg-card p-6 sm:p-8 shadow-cardHover">
          {error && (
            <div className="mb-5 p-3 rounded-xl bg-danger-soft border border-danger-border text-danger text-xs flex items-start gap-2">
              <AlertCircle className="w-4 h-4 flex-shrink-0 mt-0.5" />
              <span>{error}</span>
            </div>
          )}

          <form onSubmit={handleSubmit} className="space-y-4">
            <div>
              <label className="lg-label">Username or Email</label>
              <div className="relative">
                <Mail className="w-4 h-4 text-ink-faint absolute left-3.5 top-1/2 -translate-y-1/2 pointer-events-none" />
                <input
                  type="text"
                  value={usernameOrEmail}
                  onChange={(e) => setUsernameOrEmail(e.target.value)}
                  placeholder="e.g. johndoe or user@example.com"
                  className="lg-input pl-10"
                  required
                />
              </div>
            </div>

            <div>
              <label className="lg-label">Password</label>
              <div className="relative">
                <Lock className="w-4 h-4 text-ink-faint absolute left-3.5 top-1/2 -translate-y-1/2 pointer-events-none" />
                <input
                  type="password"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  placeholder="Enter your password"
                  className="lg-input pl-10"
                  required
                />
              </div>
            </div>

            <button type="submit" disabled={submitting} className="lg-btn-primary w-full py-2.5 text-sm">
              <span>{submitting ? 'Signing in...' : 'Sign In'}</span>
              <ArrowRight className="w-4 h-4" />
            </button>
          </form>

          {import.meta.env.DEV && (
            <div className="mt-5 pt-5 border-t border-borderSoft text-center">
              <button
                type="button"
                onClick={handleQuickDemo}
                className="text-xs text-accent hover:text-accent-hover underline font-medium"
              >
                Fill Demo Credentials (demo_user / Demo@1234)
              </button>
            </div>
          )}
        </div>

        <p className="text-center text-sm text-ink-muted">
          Don't have an account?{' '}
          <Link to="/register" className="text-accent hover:text-accent-hover font-semibold">
            Create an account
          </Link>
        </p>
      </div>
    </div>
  );
}
