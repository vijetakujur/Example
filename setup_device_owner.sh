#!/bin/bash
# Setup Device Owner to Remove "App is pinned" Dialog
# This script automates the device owner setup process

echo "=========================================="
echo "  Device Owner Setup for Kiosk Mode"
echo "=========================================="
echo ""
echo "This will set the app as Device Owner to REMOVE the 'App is pinned' dialog"
echo ""

# App package name
PACKAGE_NAME="com.example.afsal.notes"
ADMIN_RECEIVER="${PACKAGE_NAME}/.kiosk.KioskDeviceAdminReceiver"

echo "Step 1: Checking if device is connected..."
adb devices

echo ""
echo "Step 2: Checking if app is installed..."
adb shell pm list packages | grep "$PACKAGE_NAME"

if [ $? -ne 0 ]; then
    echo "ERROR: App is not installed!"
    echo "Please install the app first: adb install app-debug.apk"
    exit 1
fi

echo ""
echo "Step 3: Removing existing accounts (if any)..."
echo "WARNING: This will remove Google and other accounts from the device"
read -p "Continue? (y/n): " confirm

if [ "$confirm" != "y" ]; then
    echo "Aborted. Device owner setup requires no accounts on device."
    exit 1
fi

# Remove accounts (optional - may fail if device is not rooted)
# adb shell pm clear com.google.android.gms

echo ""
echo "Step 4: Setting device owner..."
adb shell dpm set-device-owner "$ADMIN_RECEIVER"

if [ $? -eq 0 ]; then
    echo ""
    echo "=========================================="
    echo "  ✅ SUCCESS! Device Owner Set"
    echo "=========================================="
    echo ""
    echo "The app will now:"
    echo "  ✅ Pin AUTOMATICALLY without any dialog"
    echo "  ✅ No 'App is pinned' message"
    echo "  ✅ Lock immediately on Guest Login"
    echo ""
    echo "Next steps:"
    echo "  1. Launch the app"
    echo "  2. Tap 'Guest Login'"
    echo "  3. App will lock INSTANTLY with NO dialog!"
    echo ""
else
    echo ""
    echo "=========================================="
    echo "  ❌ FAILED to set device owner"
    echo "=========================================="
    echo ""
    echo "Common reasons:"
    echo "  1. Device was not factory reset"
    echo "  2. Accounts exist on device (remove them first)"
    echo "  3. Another device owner is already set"
    echo ""
    echo "Solutions:"
    echo "  1. Factory reset: Settings > System > Reset > Erase All Data"
    echo "  2. During setup, skip Google account sign-in"
    echo "  3. Run this script immediately after factory reset"
    echo ""
fi
