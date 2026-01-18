package com.example.afsal.notes.kiosk;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.afsal.notes.R;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * TRUE KIOSK MODE (COSU) - Corporate Owned Single Use
 * This activity locks the device into a single app launcher mode
 * Users CANNOT exit, access home, recent apps, or system UI
 * Requires Android Lock Task Mode for maximum security
 */
public class GuestKioskActivity extends AppCompatActivity {
    
    private static final String TAG = "GuestKioskActivity";

    
    //private static final String TAG = "GuestKioskActivity";

    private GridView gridView;
    private Button btnExit;
    private KioskPreferences kioskPrefs;
    private List<AppInfo> allowedApps;
    private ActivityManager activityManager;
    private DevicePolicyManager devicePolicyManager;
    private ComponentName adminComponent;
    private boolean isInLockTaskMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // CRITICAL: Set up window flags BEFORE setContentView
        setupWindowFlags();
        
        setContentView(R.layout.activity_guest_kiosk);

        kioskPrefs = new KioskPreferences(this);
        activityManager = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
        devicePolicyManager = (DevicePolicyManager) getSystemService(Context.DEVICE_POLICY_SERVICE);
        adminComponent = new ComponentName(this, KioskDeviceAdminReceiver.class);
        
        gridView = findViewById(R.id.gridViewApps);
        btnExit = findViewById(R.id.btnExit);

        loadAllowedApps();
        setupGridView();

        btnExit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showExitDialog();
            }
        });
        
        // Start Lock Task Mode - this LOCKS the device to this activity
        startKioskLockTask();
        
        // Completely block all edge gestures
        blockAllSystemGestures();
    }
    
    /**
     * Configure window to completely hide and disable system UI
     */
    private void setupWindowFlags() {
        // Hide status bar and navigation bar
        getWindow().setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        );
        
        // Keep screen on
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        
        // Prevent screenshots in secure mode
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        
        // Completely hide system UI with no way to reveal it
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                | View.SYSTEM_UI_FLAG_LOW_PROFILE
            );
        }
        
        // Make system bars transparent (they're hidden anyway)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setNavigationBarColor(android.graphics.Color.TRANSPARENT);
            getWindow().setStatusBarColor(android.graphics.Color.TRANSPARENT);
        }
    }
    
    /**
     * Start Android Lock Task Mode (COSU) - AUTOMATICALLY without user prompt if Device Owner is set
     * This LOCKS the device to this activity - home button won't work
     * Displays detailed status for troubleshooting setup
     */
    private void startKioskLockTask() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            try {
                // Check device owner and lock task setup status
                boolean isDeviceOwner = false;
                boolean isWhitelisted = false;
                
                if (devicePolicyManager != null && adminComponent != null) {
                    isDeviceOwner = devicePolicyManager.isDeviceOwnerApp(getPackageName());
                    
                    // Try to get whitelisted packages (may fail on older APIs)
                    try {
                        String[] whitelistedPkgs = devicePolicyManager.getLockTaskPackages(adminComponent);
                        if (whitelistedPkgs != null) {
                            for (String pkg : whitelistedPkgs) {
                                if (pkg.equals(getPackageName())) {
                                    isWhitelisted = true;
                                    break;
                                }
                            }
                        }
                    } catch (Exception e) {
                        // getLockTaskPackages may not be available on older APIs
                        Log.d(TAG, "Cannot query lock task packages: " + e.getMessage());
                    }
                    
                    // Log the current status with indicators
                    Log.i(TAG, "=== KIOSK MODE SETUP STATUS ===");
                    Log.i(TAG, "Device Owner: " + (isDeviceOwner ? "✓ YES" : "✗ NO"));
                    Log.i(TAG, "Package Whitelisted: " + (isWhitelisted ? "✓ YES" : "✗ NO"));
                    
                    if (isDeviceOwner && !isWhitelisted) {
                        // Try to whitelist this app for lock task mode
                        try {
                            String[] packages = {getPackageName()};
                            devicePolicyManager.setLockTaskPackages(adminComponent, packages);
                            isWhitelisted = true;
                            Log.d(TAG, "✓ Auto-whitelisted app for lock task mode");
                        } catch (Exception e) {
                            Log.e(TAG, "Failed to whitelist app: " + e.getMessage());
                        }
                    }
                    
                    if (!isDeviceOwner) {
                        Log.w(TAG, "⚠ NOT Device Owner - Android will show 'App is pinned' dialog on startLockTask()");
                        Log.i(TAG, "Setup Device Owner with command:");
                        Log.i(TAG, "adb shell dpm set-device-owner " + getPackageName() + "/.kiosk.KioskDeviceAdminReceiver");
                    } else if (isWhitelisted) {
                        Log.d(TAG, "✓ Device Owner + Whitelisted = LOCKED MODE (no user prompt)");
                    }
                }
                
                // Start lock task mode
                startLockTask();
                isInLockTaskMode = true;
                
                // Verify we're in lock task mode
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    int lockTaskMode = activityManager.getLockTaskModeState();
                    if (lockTaskMode == ActivityManager.LOCK_TASK_MODE_LOCKED) {
                        Log.d(TAG, "✓ CONFIRMED: Device is LOCKED in kiosk mode (cannot exit)");
                    } else if (lockTaskMode == ActivityManager.LOCK_TASK_MODE_PINNED) {
                        Log.d(TAG, "⚠ Device is in PINNED mode (user can unpin with gesture)");
                    } else {
                        Log.w(TAG, "⚠ Lock task mode NOT active yet - waiting for user to accept pin dialog or check setup");
                    }
                }
            } catch (SecurityException e) {
                Log.e(TAG, "Cannot start lock task mode - security exception", e);
                // NO TOAST - just log the error
            }
        } else {
            Log.w(TAG, "Lock task mode not supported on this Android version (requires API 21+)");
        }
    }
    
    /**
     * Block ALL edge swipe gestures completely
     * No home button, no recent apps, no back gesture, no status bar pull
     */
    private void blockAllSystemGestures() {
        View rootView = findViewById(android.R.id.content);
        
        // Intercept ALL touch events at edges
        rootView.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                float y = event.getY();
                float x = event.getX();
                int height = v.getHeight();
                int width = v.getWidth();
                
                // BLOCK BOTTOM EDGE - Home button and recent apps gesture (navigation bar area)
                // Increased to 200px to block all swipe-up gestures
                if (y > height - 200) {
                    Log.d(TAG, "BLOCKED: Bottom edge swipe attempt (home/recent apps)");
                    return true; // Consume the event
                }
                
                // BLOCK TOP EDGE - Status bar pull-down gesture
                if (y < 200) {
                    Log.d(TAG, "BLOCKED: Top edge swipe attempt (status bar)");
                    return true;
                }
                
                // BLOCK LEFT EDGE - Back gesture
                if (x < 150) {
                    Log.d(TAG, "BLOCKED: Left edge swipe attempt (back gesture)");
                    return true;
                }
                
                // BLOCK RIGHT EDGE - Back gesture (on some devices)
                if (x > width - 150) {
                    Log.d(TAG, "BLOCKED: Right edge swipe attempt (back gesture)");
                    return true;
                }
                
                // Allow touches in the middle area for app interaction
                return false;
            }
        });
        
        // Disable system UI visibility changes
        getWindow().getDecorView().setOnSystemUiVisibilityChangeListener(null);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            // Maintain full kiosk mode when window regains focus
            enforceKioskMode();
        }
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // Enforce kiosk mode every time activity resumes
        enforceKioskMode();
    }
    
    /**
     * Continuously enforce kiosk mode settings
     */
    private void enforceKioskMode() {
        // Re-apply system UI flags
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            );
        }
    }
    
    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        // BLOCK ALL HARDWARE BUTTONS
        int keyCode = event.getKeyCode();
        
        // Block home button (might not work on all devices without device owner)
        if (keyCode == KeyEvent.KEYCODE_HOME) {
            Log.d(TAG, "BLOCKED: Home button press");
            return true;
        }
        
        // Block recent apps button
        if (keyCode == KeyEvent.KEYCODE_APP_SWITCH) {
            Log.d(TAG, "BLOCKED: Recent apps button press");
            return true;
        }
        
        // Block back button
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            Log.d(TAG, "BLOCKED: Back button press");
            return true;
        }
        
        // Block power button menu (on some devices)
        if (keyCode == KeyEvent.KEYCODE_POWER) {
            Log.d(TAG, "BLOCKED: Power button press");
            return true;
        }
        
        // Block volume buttons (optional - comment out if you want volume control)
        if (keyCode == KeyEvent.KEYCODE_VOLUME_DOWN || keyCode == KeyEvent.KEYCODE_VOLUME_UP) {
            Log.d(TAG, "BLOCKED: Volume button press");
            return true;
        }
        
        return super.dispatchKeyEvent(event);
    }
    
    @Override
    public void onBackPressed() {
        // COMPLETELY DISABLE BACK BUTTON - do nothing
        Log.d(TAG, "BLOCKED: Back button press (onBackPressed)");
    }

    private void loadAllowedApps () {
        allowedApps = new ArrayList<>();
        Set<String> allowedPackages = kioskPrefs.getAllowedApps();

        PackageManager pm = getPackageManager();

        if (allowedPackages.isEmpty()) {
            // If no apps are configured, show some default apps
            Toast.makeText(this, "No apps configured. Please contact admin.", Toast.LENGTH_LONG).show();
            return;
        }

        for (String packageName : allowedPackages) {
            try {
                ApplicationInfo appInfo = pm.getApplicationInfo(packageName, 0);
                String appName = pm.getApplicationLabel(appInfo).toString();
                Drawable appIcon = pm.getApplicationIcon(appInfo);
                allowedApps.add(new AppInfo(appName, packageName, appIcon));
            } catch (PackageManager.NameNotFoundException e) {
                e.printStackTrace();
            }
        }
    }

    private void setupGridView () {
        AppAdapter adapter = new AppAdapter(allowedApps);
        gridView.setAdapter(adapter);

        gridView.setOnItemClickListener((parent, view, position, id) -> {
            AppInfo app = allowedApps.get(position);
            launchApp(app.packageName);
        });
    }

    private void launchApp (String packageName){
        try {
            Intent intent = getPackageManager().getLaunchIntentForPackage(packageName);
            if (intent != null) {
                // Launch the app but keep this activity in the stack
                // so when user presses back, they return to kiosk
                startActivity(intent);
                Log.d(TAG, "Launched app: " + packageName);
            } else {
                Toast.makeText(this, "Cannot launch this app", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error launching app", Toast.LENGTH_SHORT).show();
            Log.e(TAG, "Error launching app: " + packageName, e);
        }
    }
    
    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        // Re-enforce kiosk mode when returning from another app
        enforceKioskMode();
        if (!isInLockTaskMode && Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            startKioskLockTask();
        }
    }

    private void showExitDialog () {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Admin Authentication Required");
        builder.setMessage("Enter admin password to exit guest mode:");

        final EditText input = new EditText(this);
        input.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        builder.setView(input);

        builder.setPositiveButton("Exit", (dialog, which) -> {
            String password = input.getText().toString();
            if (kioskPrefs.verifyAdminPassword(password)) {
                exitGuestMode();
            } else {
                Toast.makeText(GuestKioskActivity.this, "Invalid admin password", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());

        AlertDialog dialog = builder.create();
        dialog.setCancelable(true);
        dialog.show();
    }

    private void exitGuestMode() {
        kioskPrefs.setGuestMode(false);
        
        // Stop lock task mode BEFORE exiting
        if (isInLockTaskMode && Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            try {
                stopLockTask();
                isInLockTaskMode = false;
                Log.d(TAG, "Lock Task Mode stopped - exiting kiosk");
            } catch (IllegalStateException e) {
                Log.e(TAG, "Error stopping lock task mode", e);
            }
        }
        
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Ensure lock task is stopped when activity is destroyed
        if (isInLockTaskMode && Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            try {
                stopLockTask();
            } catch (IllegalStateException e) {
                // Already stopped or not in lock task mode
            }
        }
    }

    // App info class
    private static class AppInfo {
        String name;
        String packageName;
        Drawable icon;

        AppInfo(String name, String packageName, Drawable icon) {
            this.name = name;
            this.packageName = packageName;
            this.icon = icon;
        }
    }

    // Adapter for grid view
    private class AppAdapter extends BaseAdapter {
        private List<AppInfo> apps;

        AppAdapter(List<AppInfo> apps) {
            this.apps = apps;
        }

        @Override
        public int getCount() {
            return apps.size();
        }

        @Override
        public Object getItem(int position) {
            return apps.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(GuestKioskActivity.this)
                        .inflate(R.layout.item_app, parent, false);
            }

            AppInfo app = apps.get(position);

            ImageView ivIcon = convertView.findViewById(R.id.ivAppIcon);
            TextView tvName = convertView.findViewById(R.id.tvAppName);

            ivIcon.setImageDrawable(app.icon);
            tvName.setText(app.name);

            return convertView;
        }
    }
    
}
