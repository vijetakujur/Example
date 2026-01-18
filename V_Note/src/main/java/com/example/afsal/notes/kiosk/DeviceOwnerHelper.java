package com.example.afsal.notes.kiosk;

import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.os.Build;
import android.util.Log;

/**
 * Helper class for managing Device Owner features for enterprise kiosk deployments
 * 
 * Device Owner mode provides:
 * - True lock task mode that cannot be exited by users
 * - Better control over system features
 * - Enhanced security for kiosk deployments
 * 
 * Note: Setting up device owner requires:
 * - Factory reset device or provisioning during setup
 * - ADB command: adb shell dpm set-device-owner com.example.afsal.testsubject2/.kiosk.KioskDeviceAdminReceiver
 * - Or using provisioning NFC/QR code
 */
public class DeviceOwnerHelper {
    
    private static final String TAG = "DeviceOwnerHelper";
    
    private Context context;
    private DevicePolicyManager devicePolicyManager;
    private ComponentName adminComponent;
    
    public DeviceOwnerHelper(Context context) {
        this.context = context;
        this.devicePolicyManager = (DevicePolicyManager) context.getSystemService(Context.DEVICE_POLICY_SERVICE);
        // Set the Device Admin Receiver component
        this.adminComponent = new ComponentName(context, KioskDeviceAdminReceiver.class);
    }
    
    /**
     * Check if the app is the device owner
     */
    public boolean isDeviceOwner() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            if (devicePolicyManager != null && adminComponent != null) {
                return devicePolicyManager.isDeviceOwnerApp(context.getPackageName());
            }
        }
        return false;
    }
    
    /**
     * Enable full lock task mode with device owner privileges
     * This is more secure than regular startLockTask()
     */
    public boolean enableDeviceOwnerLockTask(String[] packages) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            if (isDeviceOwner() && devicePolicyManager != null && adminComponent != null) {
                try {
                    // Set lock task packages (whitelist)
                    devicePolicyManager.setLockTaskPackages(adminComponent, packages);
                    Log.d(TAG, "Device owner lock task packages set successfully");
                    return true;
                } catch (SecurityException e) {
                    Log.e(TAG, "Failed to set lock task packages: " + e.getMessage());
                    return false;
                }
            } else {
                Log.w(TAG, "Not a device owner - cannot enable device owner lock task mode");
                return false;
            }
        }
        return false;
    }
    
    /**
     * Disable system status bar in device owner mode
     */
    public boolean disableStatusBar() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (isDeviceOwner() && devicePolicyManager != null && adminComponent != null) {
                try {
                    devicePolicyManager.setStatusBarDisabled(adminComponent, true);
                    Log.d(TAG, "Status bar disabled via device owner");
                    return true;
                } catch (SecurityException e) {
                    Log.e(TAG, "Failed to disable status bar: " + e.getMessage());
                    return false;
                }
            }
        }
        return false;
    }
    
    /**
     * Re-enable status bar
     */
    public boolean enableStatusBar() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (isDeviceOwner() && devicePolicyManager != null && adminComponent != null) {
                try {
                    devicePolicyManager.setStatusBarDisabled(adminComponent, false);
                    Log.d(TAG, "Status bar enabled via device owner");
                    return true;
                } catch (SecurityException e) {
                    Log.e(TAG, "Failed to enable status bar: " + e.getMessage());
                    return false;
                }
            }
        }
        return false;
    }
    
    /**
     * Set keyguard (lock screen) disabled in device owner mode
     */
    public boolean disableKeyguard() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (isDeviceOwner() && devicePolicyManager != null && adminComponent != null) {
                try {
                    devicePolicyManager.setKeyguardDisabled(adminComponent, true);
                    Log.d(TAG, "Keyguard disabled via device owner");
                    return true;
                } catch (SecurityException e) {
                    Log.e(TAG, "Failed to disable keyguard: " + e.getMessage());
                    return false;
                }
            }
        }
        return false;
    }
    
    /**
     * Check if lock task mode is supported
     */
    public static boolean isLockTaskModeSupported() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP;
    }
    
    /**
     * Instructions for setting up device owner
     */
    public static String getDeviceOwnerSetupInstructions() {
        return "To enable full Device Owner mode:\n\n" +
               "1. Factory reset the device or use during initial setup\n" +
               "2. Connect device to computer via USB\n" +
               "3. Enable USB debugging\n" +
               "4. Run this ADB command:\n" +
               "   adb shell dpm set-device-owner com.example.afsal.testsubject2/.kiosk.KioskDeviceAdminReceiver\n\n" +
               "5. Restart the app\n\n" +
               "Alternative: Use NFC/QR code provisioning during device setup\n\n" +
               "Note: This provides maximum security but requires factory reset to remove.";
    }
}
