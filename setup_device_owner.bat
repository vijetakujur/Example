@echo off
REM Setup Device Owner to Remove "App is pinned" Dialog
REM Windows batch script version

echo ==========================================
echo   Device Owner Setup for Kiosk Mode
echo ==========================================
echo.
echo This will set the app as Device Owner to REMOVE the 'App is pinned' dialog
echo.

REM App package name
set PACKAGE_NAME=com.example.afsal.notes
set ADMIN_RECEIVER=%PACKAGE_NAME%/.kiosk.KioskDeviceAdminReceiver

echo Step 1: Checking if device is connected...
adb devices
echo.

echo Step 2: Checking if app is installed...
adb shell pm list packages | findstr "%PACKAGE_NAME%"
if errorlevel 1 (
    echo ERROR: App is not installed!
    echo Please install the app first: adb install app-debug.apk
    exit /b 1
)
echo.

echo Step 3: WARNING - Device must be factory reset with NO accounts
echo.
set /p confirm="Continue with device owner setup? (y/n): "
if /i not "%confirm%"=="y" (
    echo Aborted.
    exit /b 1
)
echo.

echo Step 4: Setting device owner...
adb shell dpm set-device-owner "%ADMIN_RECEIVER%"

if errorlevel 1 (
    echo.
    echo ==========================================
    echo   FAILED to set device owner
    echo ==========================================
    echo.
    echo Common reasons:
    echo   1. Device was not factory reset
    echo   2. Accounts exist on device (remove them first^)
    echo   3. Another device owner is already set
    echo.
    echo Solutions:
    echo   1. Factory reset: Settings ^> System ^> Reset ^> Erase All Data
    echo   2. During setup, skip Google account sign-in
    echo   3. Run this script immediately after factory reset
    echo.
) else (
    echo.
    echo ==========================================
    echo   SUCCESS! Device Owner Set
    echo ==========================================
    echo.
    echo The app will now:
    echo   - Pin AUTOMATICALLY without any dialog
    echo   - No 'App is pinned' message
    echo   - Lock immediately on Guest Login
    echo.
    echo Next steps:
    echo   1. Launch the app
    echo   2. Tap 'Guest Login'
    echo   3. App will lock INSTANTLY with NO dialog!
    echo.
)

pause
