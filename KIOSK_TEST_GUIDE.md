# Quick Test Guide - Kiosk Mode

## After Building and Installing

### 1. Launch the App
- Open the app
- You'll see Login screen with two options:
  - **Admin Login** (for configuration)
  - **Guest Login** (activates kiosk mode)

### 2. Configure Allowed Apps (as Admin)
1. Tap "Admin Login"
2. Enter password: `admin123`
3. Tap Menu (⋮) → "Guest Mode Settings"
4. Select which apps guests can access
5. Tap "Save" and go back

### 3. Test Kiosk Mode (as Guest)
1. From login screen, tap "Guest Login"
2. **First Time (without Device Owner)**:
   - Android may show "Pin this app?" dialog
   - Tap "Start" or "Pin" to accept (one-time only)
3. **With Device Owner Mode**: App locks INSTANTLY, no dialog
4. You should now be in LOCKED kiosk mode

### 4. Test Security (All Should Be BLOCKED)

#### Edge Swipes - SHOULD NOT WORK:
- ❌ Swipe up from bottom → Should NOT show home/recent apps
- ❌ Swipe down from top → Should NOT show notifications
- ❌ Swipe from left → Should NOT go back
- ❌ Swipe from right → Should NOT go back

#### Hardware Buttons - SHOULD NOT WORK:
- ❌ Home button → Should NOT exit kiosk
- ❌ Recent apps button → Should NOT show recent apps
- ❌ Back button → Should NOT work
- ❌ Volume buttons → Should NOT work (blocked by default)

#### System UI - SHOULD BE HIDDEN:
- ✓ Status bar should be HIDDEN
- ✓ Navigation bar should be HIDDEN
- ✓ No way to pull down notifications
- ✓ No way to access settings

### 5. Using Kiosk Mode
- You should see a grid of allowed apps
- Tap any app to launch it
- When you press Back from launched app, you return to kiosk
- The only visible button is "Exit Guest Mode"

### 6. Exit Kiosk Mode
1. Tap "Exit Guest Mode" button
2. Enter admin password: `admin123`
3. You'll return to login screen
4. Status bar and navigation will be restored

## Expected Behavior

### ✅ CORRECT BEHAVIOR:
- Guest launcher displays only allowed apps
- Cannot swipe to home screen
- Cannot swipe to recent apps
- Cannot pull down notifications
- Cannot access system settings
- Must enter admin password to exit
- Screen stays on continuously
- System UI is completely hidden

### ❌ IF YOU SEE THESE (Problems):
- Can swipe up to see home/recent apps → **Check lock task mode logs**
- Status bar appears → **Increase edge blocking threshold**
- Home button works → **Need Device Owner mode**
- Can access settings → **Don't include Settings in allowed apps**

## Logs to Check

Use `adb logcat` and filter for "GuestKioskActivity":

```bash
adb logcat | grep GuestKioskActivity
```

### Important Log Messages:

**✅ SUCCESS MESSAGES:**
```
Lock Task Mode started - device is now in kiosk mode
CONFIRMED: Device is LOCKED in kiosk mode
BLOCKED: Bottom edge swipe attempt (home/recent apps)
BLOCKED: Top edge swipe attempt (status bar)
BLOCKED: Home button press
```

**❌ WARNING MESSAGES:**
```
Cannot start lock task mode - app may not be whitelisted
Lock task mode NOT active - kiosk security compromised!
Device is in PINNED mode (less secure)
```

## Troubleshooting Quick Fixes

### Problem: Can still swipe up to see recent apps
**Quick Fix**: The gestures are still getting through. Try:
1. Increase blocking thresholds in code (already set to 200px)
2. Use Device Owner mode (see KIOSK_MODE_SETUP.md)

### Problem: Home button still works
**Quick Fix**: This is normal without Device Owner. For production:
1. Factory reset device
2. Run: `adb shell dpm set-device-owner com.example.afsal.notes/.kiosk.KioskDeviceAdminReceiver`
3. Then launch app

### Problem: Android shows "Pin this app?" dialog
**This is normal behavior** without Device Owner mode. You have two options:

**Option 1 (Quick - Accept Once)**:
1. Tap "Start" or "Pin" when dialog appears
2. After first acceptance, it won't ask again
3. App remembers your choice

**Option 2 (Production - Automatic, No Dialog)**:
1. Factory reset device
2. Set as Device Owner: `adb shell dpm set-device-owner com.example.afsal.notes/.kiosk.KioskDeviceAdminReceiver`
3. App will now pin AUTOMATICALLY without any dialog
1. Android version (Lock Task Mode requires Android 5.0+)
2. Check logcat for crash details
3. Verify AndroidManifest has `lockTaskMode="if_whitelisted"`

### Problem: Status bar keeps appearing
**Quick Fix**:
1. This happens on some devices due to manufacturer customizations
2. Increase edge blocking from 200px to 250px or 300px
3. Use Device Owner mode for system-level status bar blocking

## Quick Command Reference

```bash
# Install app
adb install -r app-debug.apk

# Watch logs
adb logcat | grep "GuestKiosk\|LockTask"

# If stuck - remove device owner (factory reset device first)
adb shell dpm remove-active-admin com.example.afsal.notes/.kiosk.KioskDeviceAdminReceiver

# Set as device owner (requires factory reset device first!)
adb shell dpm set-device-owner com.example.afsal.notes/.kiosk.KioskDeviceAdminReceiver

# Check if device owner is set
adb shell dumpsys device_policy | grep "Device Owner"
```

## Test Checklist

Before deploying to production:

- [ ] Guest login activates kiosk mode
- [ ] Cannot swipe up to home/recent apps
- [ ] Cannot swipe down to notifications
- [ ] Cannot use back gesture from edges
- [ ] Home button disabled (or need Device Owner)
- [ ] Can launch allowed apps from kiosk
- [ ] Return to kiosk after pressing back in app
- [ ] Exit button requires admin password
- [ ] Status bar is hidden
- [ ] Navigation bar is hidden
- [ ] Screen stays on continuously
- [ ] Cannot take screenshots (FLAG_SECURE)

## Performance Notes

- Screen will stay on continuously (FLAG_KEEP_SCREEN_ON)
- This is intentional for kiosk deployments
- For battery saving, connect device to power
- Or modify `getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)` if needed

---

For full setup instructions and Device Owner mode, see **KIOSK_MODE_SETUP.md**
