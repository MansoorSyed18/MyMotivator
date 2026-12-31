import { useEffect } from 'react';
import { useNavigate, useLocation } from 'react-router-dom';
import { App as CapApp } from '@capacitor/app';
import { StatusBar, Style } from '@capacitor/status-bar';
import { SplashScreen } from '@capacitor/splash-screen';
import { useAuth } from '../context/AuthContext';
import api from '../services/api';
import { isNativeAlarmAvailable, syncActivitiesToNativeAlarms } from '../services/nativeAlarmService';

/**
 * Handles Android-native lifecycle integration:
 * - StatusBar styling
 * - SplashScreen dismissal
 * - Hardware back-button navigation
 * - Automatic native alarm synchronization on login and app foreground resume
 */
export default function MobileAppBridge() {
  const navigate = useNavigate();
  const location = useLocation();
  const { user, isAuthenticated } = useAuth();

  // Status bar + splash screen initialization
  useEffect(() => {
    if (!isNativeAlarmAvailable()) return;

    const initChrome = async () => {
      try {
        await StatusBar.setStyle({ style: Style.Dark });
        await StatusBar.setBackgroundColor({ color: '#0f172a' });
        await StatusBar.setOverlaysWebView({ overlay: false });
      } catch (e) {
        console.warn('StatusBar init skipped', e);
      }
      try {
        await SplashScreen.hide();
      } catch (e) {
        console.warn('SplashScreen hide skipped', e);
      }
    };

    initChrome();
  }, []);

  // Android hardware back button handling
  useEffect(() => {
    if (!isNativeAlarmAvailable()) return;

    let handle;
    const register = async () => {
      handle = await CapApp.addListener('backButton', ({ canGoBack }) => {
        const rootRoutes = ['/', '/login', '/register'];
        if (rootRoutes.includes(location.pathname)) {
          CapApp.exitApp();
        } else if (canGoBack || window.history.length > 1) {
          navigate(-1);
        } else {
          navigate('/');
        }
      });
    };

    register();
    return () => {
      if (handle && typeof handle.remove === 'function') {
        handle.remove();
      }
    };
  }, [navigate, location.pathname]);

  // Automatic native alarm sync when authenticated and on app resume
  useEffect(() => {
    if (!isNativeAlarmAvailable() || !isAuthenticated || !user) return;

    const syncNow = async () => {
      try {
        const res = await api.get('/activities');
        if (Array.isArray(res.data)) {
          await syncActivitiesToNativeAlarms(res.data, 'Asia/Kolkata');
        }
      } catch (e) {
        // Offline or backend unreachable: keep existing locally persisted native alarms intact!
        console.warn('Background alarm sync skipped (preserving local alarms):', e.message);
      }
    };

    syncNow();

    let stateHandle;
    const listenResume = async () => {
      stateHandle = await CapApp.addListener('appStateChange', ({ isActive }) => {
        if (isActive) {
          syncNow();
        }
      });
    };
    listenResume();

    return () => {
      if (stateHandle && typeof stateHandle.remove === 'function') {
        stateHandle.remove();
      }
    };
  }, [isAuthenticated, user]);

  return null;
}
