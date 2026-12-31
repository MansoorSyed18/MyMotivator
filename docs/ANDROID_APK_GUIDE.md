# LifeGrid – Android APK & Native Alarm Guide

## 1. Architecture Summary

- **App ID:** `com.lifegrid.app`
- **App Name:** `LifeGrid`
- **Container:** Capacitor 7 packaging the existing React + Vite web app (`frontend/dist`)
- **Backend:** Existing Spring Boot 3.3.5 + MySQL 8.4 (unchanged architecture; runtime-configurable server URL)
- **Native Alarm Engine (`com.lifegrid.app.alarm`):**
  - `AlarmManager.setAlarmClock(...)` (exact alarms with Doze wake-up & status-bar alarm icon)
  - Honest inexact fallback (`setAndAllowWhileIdle(...)`) when exact-alarm permission is revoked
  - `AlarmForegroundService` (`mediaPlayback` foreground service) with `AudioAttributes.USAGE_ALARM` WAV tones, vibration, and partial `WakeLock`
  - `AlarmRingingActivity` full-screen lock-screen UI with **Snooze** and **Stop Alarm** (never auto-completes the activity)
  - `BootAndTimeReceiver` restoring alarms after reboot, time change, timezone change, or app update
  - `AlarmStore` persisting alarms locally in `SharedPreferences` (offline-safe)
  - `ClockAppSync` using official `AlarmClock.ACTION_SET_ALARM` with user confirmation (`EXTRA_SKIP_UI = false`)

---

## 2. Installing the Debug APK on Your Android Phone

**APK path:**
```
frontend/android/app/build/outputs/apk/debug/app-debug.apk
```

1. Copy `app-debug.apk` to your Android phone via USB cable, Google Drive, Quick Share, or WhatsApp.
2. Open the file on your phone.
3. When prompted, allow **"Install unknown apps"** for your File Manager or browser.
4. Tap **Install**, then open **LifeGrid**.

---

## 3. Configuring the Backend Server URL

`localhost` on an Android phone refers to the **phone itself**, not your laptop.

1. Open **LifeGrid** on your phone.
2. On the Login screen, tap **Configure** (or open **Settings** from the menu).
3. Enter your backend URL and tap **Save & Test**:
   - **Local Wi-Fi development** (phone & laptop on the same Wi-Fi):
     `http://10.14.183.244:8080/api`
     *(Allow TCP port `8080` inbound in Windows Defender Firewall on Private networks if needed.)*
   - **Android Emulator:**
     `http://10.0.2.2:8080/api`
   - **Production HTTPS (recommended for daily use):**
     `https://your-lifegrid-backend-domain/api`
4. To bake a production HTTPS backend URL directly into future APK builds, set `VITE_API_URL` before running `build_android_apk.cmd`:
   ```powershell
   $env:VITE_API_URL="https://your-lifegrid-backend-domain/api"
   .\build_android_apk.cmd
   ```

---

## 4. Recommended Android Settings for Reliable Alarms

Open **LifeGrid → Settings** after installing:
1. Allow **Notifications** (`POST_NOTIFICATIONS` on Android 13+).
2. Enable **Exact Alarms** (`SCHEDULE_EXACT_ALARM` on Android 12+).
3. Enable **Lock-Screen Alarm UI** (`USE_FULL_SCREEN_INTENT` on Android 14+).
4. Set **Battery Usage** to **Unrestricted / Don't optimize** (especially on Xiaomi/MIUI, Samsung One UI, OnePlus/ColorOS, Oppo, Vivo, Realme).
5. Tap **Test Alarm (5s)**, minimize or lock your phone, and verify the ringing UI appears.

---

## 5. Default Clock App Synchronization Limitations

LifeGrid distinguishes clearly between two systems:
- **A. LifeGrid Native Alarm:** Managed automatically by LifeGrid (`AlarmManager`). Created, updated, rescheduled, and cancelled automatically whenever you edit or delete a schedule.
- **B. Android Default Clock App:** Triggered by tapping **Add to Clock** on a schedule card via `AlarmClock.ACTION_SET_ALARM`.
  - Always opens the Clock app confirmation screen (`EXTRA_SKIP_UI = false`) so you confirm before saving and avoid silent duplicates.
  - Android does **not** provide a universal API for third-party apps to read, edit, or delete alarms inside the default Clock app once created.
  - Clock app behavior varies across manufacturers (Google Clock, Samsung Clock, OnePlus, Xiaomi).

---

## 6. Known Android Lifecycle Limitations

- **Force Stop:** If you manually tap *Force Stop* in Android App Settings, Android blocks all `AlarmManager` broadcasts and `BOOT_COMPLETED` receivers until you reopen LifeGrid.
- **Permission Revocation:** Revoking Exact Alarm permission causes LifeGrid to fall back to inexact scheduling and report `SCHEDULED_INEXACT` honestly in the UI.
- **Security:** No database passwords, JWT secrets, or Gmail credentials are packaged inside the APK.

---

## 7. Building a Signed Release APK (Optional)

Release signing credentials are intentionally **not** hardcoded or generated into source control. To create your own release keystore safely:

```powershell
& "C:\Users\smans\.gemini\antigravity\tools\jdk21\bin\keytool.exe" -genkeypair -v `
  -keystore "$HOME\lifegrid-release.jks" `
  -alias lifegrid `
  -keyalg RSA -keysize 2048 -validity 10000
```

Keep `lifegrid-release.jks` and its password outside Git. In `frontend/android/app/build.gradle`, configure `signingConfigs.release` reading passwords from environment variables (`LIFEGRID_STORE_PASSWORD`, `LIFEGRID_KEY_PASSWORD`), then run:

```cmd
cd frontend\android
gradlew.bat assembleRelease
```
