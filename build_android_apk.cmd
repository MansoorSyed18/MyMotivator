@echo off
setlocal
set "JAVA_HOME=C:\Users\smans\.gemini\antigravity\tools\jdk21"
set "ANDROID_HOME=C:\Users\smans\AppData\Local\Android\Sdk"
set "ANDROID_SDK_ROOT=C:\Users\smans\AppData\Local\Android\Sdk"
set "PATH=%JAVA_HOME%\bin;%ANDROID_HOME%\platform-tools;C:\Users\smans\.gemini\antigravity\tools\node;%PATH%"

echo [1/3] Building LifeGrid React frontend...
cd /d "%~dp0frontend"
call npm.cmd run build || exit /b 1

echo [2/3] Syncing Capacitor Android project...
call npx.cmd cap sync android || exit /b 1

echo [3/3] Building Android Debug APK...
cd /d "%~dp0frontend\android"
call gradlew.bat assembleDebug || exit /b 1

echo.
echo SUCCESS! Debug APK generated at:
echo   %~dp0frontend\android\app\build\outputs\apk\debug\app-debug.apk
