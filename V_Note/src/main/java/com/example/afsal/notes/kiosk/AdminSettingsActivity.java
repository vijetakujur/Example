package com.example.afsal.notes.kiosk;

import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.afsal.notes.R;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Admin settings activity for configuring guest mode
 */
public class AdminSettingsActivity extends AppCompatActivity {

    private ListView listView;
    private Button btnSave, btnChangePassword;
    private KioskPreferences kioskPrefs;
    private List<AppItem> installedApps;
    private Set<String> selectedApps;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_settings);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Guest Mode Settings");
        }

        kioskPrefs = new KioskPreferences(this);
        selectedApps = new HashSet<>(kioskPrefs.getAllowedApps());

        listView = findViewById(R.id.listViewApps);
        btnSave = findViewById(R.id.btnSave);
        btnChangePassword = findViewById(R.id.btnChangePassword);

        loadInstalledApps();
        setupListView();

        btnSave.setOnClickListener(v -> saveSettings());
        btnChangePassword.setOnClickListener(v -> showChangePasswordDialog());
    }

    private void loadInstalledApps() {
        installedApps = new ArrayList<>();
        PackageManager pm = getPackageManager();
        
        List<ApplicationInfo> apps = pm.getInstalledApplications(PackageManager.GET_META_DATA);
        
        for (ApplicationInfo appInfo : apps) {
            // Only show launchable apps
            Intent launchIntent = pm.getLaunchIntentForPackage(appInfo.packageName);
            if (launchIntent != null && (appInfo.flags & ApplicationInfo.FLAG_SYSTEM) == 0) {
                String appName = pm.getApplicationLabel(appInfo).toString();
                Drawable appIcon = pm.getApplicationIcon(appInfo);
                boolean isSelected = selectedApps.contains(appInfo.packageName);
                installedApps.add(new AppItem(appName, appInfo.packageName, appIcon, isSelected));
            }
        }
    }

    private void setupListView() {
        AppSelectionAdapter adapter = new AppSelectionAdapter(installedApps);
        listView.setAdapter(adapter);
    }

    private void saveSettings() {
        Set<String> allowedPackages = new HashSet<>();
        for (AppItem app : installedApps) {
            if (app.isSelected) {
                allowedPackages.add(app.packageName);
            }
        }
        
        kioskPrefs.setAllowedApps(allowedPackages);
        Toast.makeText(this, "Settings saved. " + allowedPackages.size() + " apps allowed.", Toast.LENGTH_SHORT).show();
        finish();
    }

    private void showChangePasswordDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Change Admin Password");
        
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_change_password, null);
        final EditText etOldPassword = dialogView.findViewById(R.id.etOldPassword);
        final EditText etNewPassword = dialogView.findViewById(R.id.etNewPassword);
        final EditText etConfirmPassword = dialogView.findViewById(R.id.etConfirmPassword);
        
        builder.setView(dialogView);
        
        builder.setPositiveButton("Change", (dialog, which) -> {
            String oldPassword = etOldPassword.getText().toString();
            String newPassword = etNewPassword.getText().toString();
            String confirmPassword = etConfirmPassword.getText().toString();
            
            if (!kioskPrefs.verifyAdminPassword(oldPassword)) {
                Toast.makeText(this, "Incorrect current password", Toast.LENGTH_SHORT).show();
                return;
            }
            
            if (newPassword.isEmpty() || newPassword.length() < 4) {
                Toast.makeText(this, "Password must be at least 4 characters", Toast.LENGTH_SHORT).show();
                return;
            }
            
            if (!newPassword.equals(confirmPassword)) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
                return;
            }
            
            kioskPrefs.setAdminPassword(newPassword);
            Toast.makeText(this, "Password changed successfully", Toast.LENGTH_SHORT).show();
        });
        
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // App item class
    private static class AppItem {
        String name;
        String packageName;
        Drawable icon;
        boolean isSelected;

        AppItem(String name, String packageName, Drawable icon, boolean isSelected) {
            this.name = name;
            this.packageName = packageName;
            this.icon = icon;
            this.isSelected = isSelected;
        }
    }

    // Adapter for list view
    private class AppSelectionAdapter extends BaseAdapter {
        private List<AppItem> apps;

        AppSelectionAdapter(List<AppItem> apps) {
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
                convertView = LayoutInflater.from(AdminSettingsActivity.this)
                        .inflate(R.layout.item_app_selection, parent, false);
            }

            AppItem app = apps.get(position);

            ImageView ivIcon = convertView.findViewById(R.id.ivAppIcon);
            TextView tvName = convertView.findViewById(R.id.tvAppName);
            CheckBox checkbox = convertView.findViewById(R.id.checkboxApp);

            ivIcon.setImageDrawable(app.icon);
            tvName.setText(app.name);
            checkbox.setChecked(app.isSelected);

            checkbox.setOnCheckedChangeListener((buttonView, isChecked) -> {
                app.isSelected = isChecked;
            });

            convertView.setOnClickListener(v -> {
                app.isSelected = !app.isSelected;
                checkbox.setChecked(app.isSelected);
            });

            return convertView;
        }
    }
}
