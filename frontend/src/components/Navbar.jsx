import React, { useState, useEffect } from 'react';
import { Link, useLocation } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import {
  CheckCircle2,
  Calendar,
  BarChart3,
  Bell,
  LogOut,
  User,
  Menu,
  X,
  Clock,
  CalendarDays,
  Settings as SettingsIcon,
} from 'lucide-react';

const Navbar = () => {
  const { user, logout } = useAuth();
  const location = useLocation();
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);
  const [currentTime, setCurrentTime] = useState('');

  useEffect(() => {
    const updateTime = () => {
      const now = new Date();
      const formatted = now.toLocaleTimeString('en-US', {
        timeZone: 'Asia/Kolkata',
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit',
        hour12: true,
      });
      setCurrentTime(formatted);
    };
    updateTime();
    const interval = setInterval(updateTime, 1000);
    return () => clearInterval(interval);
  }, []);

  const navLinks = [
    { name: 'Dashboard', path: '/', icon: CheckCircle2 },
    { name: 'Activities', path: '/activities', icon: CalendarDays },
    { name: 'Schedules', path: '/schedules', icon: Calendar },
    { name: 'Analytics', path: '/analytics', icon: BarChart3 },
    { name: 'Notifications', path: '/notifications', icon: Bell },
    { name: 'Settings', path: '/settings', icon: SettingsIcon },
  ];

  const isActive = (path) => location.pathname === path;

  return (
    <nav className="bg-surface/95 backdrop-blur-md border-b border-borderSoft sticky top-0 z-40 w-full">
      <div className="w-full max-w-[1280px] mx-auto px-4 sm:px-6 lg:px-8 h-16 flex items-center justify-between gap-3">
        {/* Brand Logo */}
        <Link to="/" className="flex items-center gap-2.5 flex-shrink-0 group">
          <div className="w-9 h-9 rounded-xl bg-gradient-to-tr from-accent to-mist flex items-center justify-center shadow-sm group-hover:opacity-95 transition-opacity flex-shrink-0">
            <CheckCircle2 className="w-5 h-5 text-white" />
          </div>
          <div className="flex flex-col justify-center leading-none">
            <span className="text-base font-bold tracking-tight text-ink">MyMotivator</span>
            <span className="text-[10px] text-ink-muted tracking-wider uppercase font-semibold mt-0.5">
              Productivity
            </span>
          </div>
        </Link>

        {/* Desktop Navigation (aligned on one baseline, zero wrapping) */}
        <div className="hidden lg:flex items-center justify-center gap-1 min-w-0">
          {navLinks.map((link) => {
            const Icon = link.icon;
            const active = isActive(link.path);
            return (
              <Link
                key={link.path}
                to={link.path}
                className={`inline-flex items-center gap-1.5 h-9 px-2.5 xl:px-3 rounded-xl text-[13px] font-medium whitespace-nowrap transition-colors border ${
                  active
                    ? 'bg-accent-soft text-accent border-accent-border'
                    : 'text-ink-secondary hover:text-ink hover:bg-subtle border-transparent'
                }`}
              >
                <Icon className="w-4 h-4 flex-shrink-0" />
                <span>{link.name}</span>
              </Link>
            );
          })}
        </div>

        {/* Right Side: Clock + Profile + Logout */}
        <div className="hidden lg:flex items-center gap-2.5 flex-shrink-0">
          <div className="hidden xl:inline-flex items-center gap-1.5 h-9 bg-subtle px-3 rounded-xl border border-borderSoft text-xs text-ink-secondary font-mono whitespace-nowrap">
            <Clock className="w-3.5 h-3.5 text-accent flex-shrink-0" />
            <span>{currentTime || 'IST'}</span>
          </div>

          {user && (
            <div className="flex items-center gap-2 pl-2.5 border-l border-borderSoft h-9">
              <div className="w-8 h-8 rounded-full bg-accent-soft border border-accent-border flex items-center justify-center text-accent font-bold text-xs flex-shrink-0">
                {user.username ? user.username.charAt(0).toUpperCase() : <User className="w-4 h-4" />}
              </div>
              <div className="hidden xl:flex flex-col justify-center leading-none">
                <span className="text-xs font-semibold text-ink max-w-[96px] truncate">
                  {user.username || 'User'}
                </span>
                <span className="text-[10px] text-ink-muted mt-0.5">IST • Active</span>
              </div>
              <button
                onClick={logout}
                title="Log out"
                aria-label="Log out"
                className="w-8 h-8 inline-flex items-center justify-center text-ink-muted hover:text-danger hover:bg-danger-soft rounded-lg transition-colors flex-shrink-0"
              >
                <LogOut className="w-4 h-4" />
              </button>
            </div>
          )}
        </div>

        {/* Tablet / Mobile Controls */}
        <div className="flex lg:hidden items-center gap-2 flex-shrink-0">
          <div className="hidden sm:inline-flex items-center gap-1 h-8 text-[11px] font-mono text-ink-secondary bg-subtle px-2.5 rounded-lg border border-borderSoft whitespace-nowrap">
            <Clock className="w-3 h-3 text-accent flex-shrink-0" />
            <span>{currentTime}</span>
          </div>
          <button
            onClick={() => setMobileMenuOpen(!mobileMenuOpen)}
            className="w-9 h-9 inline-flex items-center justify-center rounded-xl text-ink-secondary hover:text-ink hover:bg-subtle focus:outline-none"
            aria-label="Toggle menu"
          >
            {mobileMenuOpen ? <X className="w-5 h-5" /> : <Menu className="w-5 h-5" />}
          </button>
        </div>
      </div>

      {/* Tablet / Mobile Dropdown */}
      {mobileMenuOpen && (
        <div className="lg:hidden bg-surface border-t border-borderSoft px-4 pt-2 pb-4 space-y-1 shadow-cardHover">
          {navLinks.map((link) => {
            const Icon = link.icon;
            const active = isActive(link.path);
            return (
              <Link
                key={link.path}
                to={link.path}
                onClick={() => setMobileMenuOpen(false)}
                className={`flex items-center gap-3 h-10 px-3 rounded-xl text-sm font-medium border ${
                  active
                    ? 'bg-accent-soft text-accent border-accent-border'
                    : 'text-ink-secondary hover:text-ink hover:bg-subtle border-transparent'
                }`}
              >
                <Icon className="w-4 h-4 flex-shrink-0" />
                <span>{link.name}</span>
              </Link>
            );
          })}

          {user && (
            <div className="pt-3 mt-2 border-t border-borderSoft flex items-center justify-between gap-2">
              <div className="flex items-center gap-2.5 min-w-0">
                <div className="w-8 h-8 rounded-full bg-accent-soft border border-accent-border flex items-center justify-center text-accent text-xs font-bold flex-shrink-0">
                  {user.username ? user.username.charAt(0).toUpperCase() : 'U'}
                </div>
                <span className="text-sm font-semibold text-ink truncate">{user.username}</span>
              </div>
              <button
                onClick={() => {
                  setMobileMenuOpen(false);
                  logout();
                }}
                className="inline-flex items-center gap-1.5 h-8 px-3 text-xs font-semibold text-danger hover:bg-danger-soft rounded-lg transition-colors flex-shrink-0"
              >
                <LogOut className="w-4 h-4" />
                <span>Log out</span>
              </button>
            </div>
          )}
        </div>
      )}
    </nav>
  );
};

export default Navbar;
