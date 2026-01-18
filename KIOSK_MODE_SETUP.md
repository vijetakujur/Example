# Kiosk Mode Setup Guide

## Overview
The Guest Mode in this app is a **TRUE KIOSK MODE (COSU - Corporate Owned Single Use)**. When activated, the device is completely locked to the guest launcher, and users cannot:
- Exit to home screen
- Access recent apps
- Pull down notifications or status bar
- Use back button or navigation gestures
- Access any system settings
- Take screenshots

## Security Features Implemented

### 1. Android Lock Task Mode
- Uses `startLockTask()` to lock device to the kiosk activity
- Home button, recent apps, and back gestures are disabled by the OS
- The only way to exit is with admin password

### 2. System UI Completely Hidden
- Status bar hidden and cannot be pulled down
- Navigation bar hidden and gestures blocked
- All edge swipes (top, bottom, left, right) are intercepted and blocked
- IMMERSIVE_STICKY mode prevents UI from appearing

### 3. Hardware Button Blocking
- Home button blocked (via lock task mode)
- Recent apps button blocked
- Back button blocked
- Volume buttons blocked (optional)
- Power button interactions limited

### 4. Edge Gesture Blocking
- Bottom edge (200px): Blocks home/recent apps swipe gestures
- Top edge (200px): Blocks status bar pull-down
- Left edge (150px): Blocks back gesture
- Right edge (150px): Blocks back gesture

## Setup Instructions

### Method 1: Basic Lock Task Mode (For Testing - May Show Pin Dialog)
This method works immediately but may show a one-time pin confirmation dialog:

1. Build and install the app
2. Launch the app and select "Guest Login"
3. **First time**: Android may show a dialog asking to "Pin this app?"
   - Tap "Start" or "Pin" to confirm
   - This is a one-time confirmation
4. After first pin, subsequent logins will activate automatically
5. To exit, tap "Exit Guest Mode" and enter admin password (default: admin123)

**Limitations**: 
- First time may show pin confirmation dialog
- User must accept the pin request once
- Home button might still work on some devices

### Method 2: Device Owner Mode (AUTOMATIC - NO Dialog, Maximum Security)
This provides automatic pinning without ANY user prompt - the app locks immediately:

#### Prerequisites:
- Factory reset device OR brand new device before first setup
- USB debugging enabled
- ADB tools installed on your computer

#### Steps:

1. **Factory Reset** (if device was previously used):
   ```
   Settings > System > Reset Options > Erase All Data (Factory Reset)
   ```

2. **Enable USB Debugging** (during initial setup or after reset):
   ```
   Settings > About Phone > Tap "Build Number" 7 times
   Settings > Developer Options > Enable USB Debugging
   ```

3. **Install the app** but DON'T open it yet:
   ```bash
   adb install app-debug.apk
   ```

4. **Set as Device Owner** via ADB:
   ```bash
   adb shell dpm set-device-owner com.example.afsal.notes/.kiosk.KioskDeviceAdminReceiver
   ```
   
   **Note**: Replace `com.example.afsal.notes` with your actual package name if different.

5. **Launch the app** and select Guest Login

#### Benefits of Device Owner Mode:
- **AUTOMATIC pinning - NO user dialog or prompt**
- **Instant lock** - app activates kiosk mode immediately
- Absolute control - home button completely disabled by system
- Status bar can be hidden at system level
- App cannot be uninstalled or force-stopped
- Maximum security for production kiosk deployments

### Method 3: Launcher Replacement (Alternative)
Set the app as the default launcher:

1. Install the app
2. Press Home button
3. Select this app as default launcher
4. Check "Always"

**Note**: This approach is less secure as users can still access other launchers from Settings.

## Testing the Kiosk Mode

After enabling guest mode, test that these actions are blocked:

- [ ] Swipe up from bottom - should NOT show home/recent apps
- [ ] Swipe down from top - should NOT show notifications/status bar
- [ ] Swipe from left edge - should NOT trigger back gesture
- [ ] Swipe from right edge - should NOT trigger back gesture
- [ ] Press Home button - should NOT exit kiosk
- [ ] Press Recent Apps button - should NOT work
- [ ] Press Back button - should NOT work
- [ ] Long press on screen - should NOT show any system menus

## Troubleshooting

### "Cannot start lock task mode" error
**Cause**: App is not whitelisted for lock task mode or device owner is not set

**Solutions**:
1. If using Device Owner mode: Ensure you ran the `dpm set-device-owner` command successfully
2. For Android 9+: You may need to add the app to the lock task whitelist via Device Policy Manager

### Home button still works
**Cause**: Not using Device Owner mode

**Solution**: 
- Follow Method 2 (Device Owner Mode) for complete home button blocking
- OR use Method 3 (Launcher Replacement) as a workaround

### Can still pull down status bar
**Cause**: System UI flags may not be applying correctly

**Solutions**:
1. Ensure Android version is 4.4+ (KitKat or higher)
2. Try increasing edge blocking thresholds in `blockAllSystemGestures()` method
3. Use Device Owner mode to disable status bar at system level

### Device is stuck in kiosk mode!
**Solution**:
1. Tap "Exit Guest Mode" button in the app
2. Enter admin password: `admin123` (default)
3. If that doesn't work:
   - Boot into Safe Mode (hold power button, long press "Power Off")
   - Uninstall the app or remove device owner via ADB:
     ```bash
     adb shell dpm remove-active-admin com.example.afsal.notes/.kiosk.KioskDeviceAdminReceiver
     ```

## Configuring Allowed Apps

As admin:
1. Login with admin credentials
2. Go to Menu > Guest Mode Settings
3. Select which apps guests can access
4. Save configuration
5. When users login as guest, they'll only see those apps

## Security Recommendations

For production kiosk deployments:

1. **Use Device Owner Mode** - Provides strongest security
2. **Change Default Admin Password** - Don't use "admin123" in production
3. **Hide Settings App** - Don't include Settings in allowed apps list
4. **Disable Developer Options** - Before handing device to users
5. **Enable MDM** - Consider using Mobile Device Management for enterprise deployments
6. **Physical Security** - Secure power button to prevent forced reboots
7. **Network Restrictions** - Use firewall/MDM to restrict network access if needed

## Code Architecture

The kiosk implementation consists of:

- **GuestKioskActivity.java**: Main kiosk activity with lock task mode
- **LoginActivity.java**: Entry point for admin/guest selection
- **KioskPreferences.java**: Stores kiosk configuration and allowed apps
- **AdminSettingsActivity.java**: Configure which apps are allowed for guests
- **DeviceOwnerHelper.java**: Helper for device owner features (if implemented)

Key security methods:
- `startKioskLockTask()`: Activates Android lock task mode
- `blockAllSystemGestures()`: Intercepts and blocks edge swipes
- `dispatchKeyEvent()`: Blocks hardware button presses
- `setupWindowFlags()`: Hides system UI completely

## Support

For issues or questions:
1. Check Android version compatibility (Android 5.0+ for lock task mode)
2. Verify permissions in AndroidManifest.xml
3. Check logcat for "GuestKioskActivity" tag messages
4. Review device manufacturer restrictions (some OEMs modify Android behavior)

---

**Last Updated**: January 2026
**Android Compatibility**: Android 4.4+ (Lock Task Mode requires 5.0+)
