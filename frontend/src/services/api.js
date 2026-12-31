import axios from 'axios';
import { Capacitor } from '@capacitor/core';

export const API_URL_STORAGE_KEY = 'mymotivator_api_base_url';
const LEGACY_API_URL_KEY = 'lifegrid_api_base_url';

export function isNativeAndroid() {
  try {
    return Capacitor.isNativePlatform() && Capacitor.getPlatform() === 'android';
  } catch {
    return false;
  }
}

export function normalizeApiUrl(rawUrl) {
  if (!rawUrl || typeof rawUrl !== 'string') return '';
  let url = rawUrl.trim().replace(/\/+$/, '');
  if (!url) return '';
  // Ensure protocol is present if user typed bare host:port
  if (!/^https?:\/\//i.test(url)) {
    url = `https://${url}`;
  }
  // Append /api if user passed only origin/domain
  if (!/\/api$/i.test(url)) {
    url = `${url}/api`;
  }
  return url;
}

export function getApiBaseUrl() {
  try {
    const stored = localStorage.getItem(API_URL_STORAGE_KEY) || localStorage.getItem(LEGACY_API_URL_KEY);
    if (stored && stored.trim()) {
      return normalizeApiUrl(stored);
    }
  } catch {
    // ignore storage errors
  }

  const envUrl = import.meta.env.VITE_API_BASE_URL || import.meta.env.VITE_API_URL;
  if (envUrl && envUrl.trim()) {
    return normalizeApiUrl(envUrl);
  }

  // On native Android, NEVER default to localhost (localhost on a phone is the phone itself).
  if (isNativeAndroid()) {
    return '';
  }

  // On web, use relative /api (handled by Vite dev proxy or Nginx reverse proxy).
  return '/api';
}

export function isBackendUrlConfigured() {
  const url = getApiBaseUrl();
  return Boolean(url && url.trim());
}

export function setApiBaseUrl(rawUrl) {
  const normalized = normalizeApiUrl(rawUrl);
  if (!normalized) {
    localStorage.removeItem(API_URL_STORAGE_KEY);
  } else {
    localStorage.setItem(API_URL_STORAGE_KEY, normalized);
  }
  api.defaults.baseURL = getApiBaseUrl() || '/api';
  return normalized;
}

export function clearApiBaseUrl() {
  localStorage.removeItem(API_URL_STORAGE_KEY);
  localStorage.removeItem(LEGACY_API_URL_KEY);
  api.defaults.baseURL = getApiBaseUrl() || '/api';
}

export async function testBackendConnection(rawUrl) {
  const baseUrl = rawUrl !== undefined ? normalizeApiUrl(rawUrl) : getApiBaseUrl();
  if (!baseUrl) {
    return { ok: false, message: 'No backend URL configured. Enter your server URL (e.g. http://YOUR-PC-IP:8080/api or https://your-api.example.com/api).' };
  }

  const startMs = Date.now();
  try {
    const res = await axios.get(`${baseUrl}/health`, { timeout: 8000 });
    const latencyMs = Date.now() - startMs;
    return {
      ok: true,
      url: baseUrl,
      latencyMs,
      data: res.data,
      message: `Connected to MyMotivator (${res.data?.status || 'UP'}) in ${latencyMs} ms`,
    };
  } catch (err) {
    if (err.response && err.response.status === 404) {
      // Older backend without /api/health — check /api/auth/me returns 401/403
      try {
        await axios.get(`${baseUrl}/auth/me`, { timeout: 8000 });
        return { ok: true, url: baseUrl, latencyMs: Date.now() - startMs, message: 'Connected (auth endpoint reachable).' };
      } catch (innerErr) {
        if (innerErr.response && (innerErr.response.status === 401 || innerErr.response.status === 403 || innerErr.response.status === 200)) {
          return { ok: true, url: baseUrl, latencyMs: Date.now() - startMs, message: 'Backend reachable (legacy version without /api/health).' };
        }
      }
    }
    const reason = err.code === 'ECONNABORTED'
      ? 'Connection timed out'
      : err.response
        ? `Server responded with HTTP ${err.response.status}`
        : err.message || 'Network unreachable';
    return { ok: false, url: baseUrl, message: `${reason}. Verify server URL, Wi-Fi/HTTPS, and firewall rules.` };
  }
}

const api = axios.create({
  baseURL: getApiBaseUrl() || '/api',
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json',
  },
});

api.interceptors.request.use(
  (config) => {
    const resolvedBase = getApiBaseUrl();
    if (isNativeAndroid() && !resolvedBase) {
      const err = new Error('Backend server URL is not configured. Open Server Settings to set your backend URL.');
      err.code = 'BACKEND_URL_MISSING';
      return Promise.reject(err);
    }
    config.baseURL = resolvedBase || '/api';

    const token =
      localStorage.getItem('mymotivator_token') ||
      localStorage.getItem('lifegrid_token') ||
      localStorage.getItem('dailytrack_token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response && error.response.status === 401) {
      localStorage.removeItem('mymotivator_token');
      localStorage.removeItem('mymotivator_user');
      localStorage.removeItem('lifegrid_token');
      localStorage.removeItem('lifegrid_user');
      localStorage.removeItem('dailytrack_token');
      localStorage.removeItem('dailytrack_user');
      if (window.location.pathname !== '/login' && window.location.pathname !== '/register' && window.location.pathname !== '/settings') {
        window.location.href = '/login';
      }
    }
    return Promise.reject(error);
  }
);

export default api;
