package com.example.afsal.notes.kiosk;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.afsal.notes.R;
import com.example.afsal.notes.views.MainActivity;

/**
 * Login screen that allows users to choose between Admin and Guest modes
 */
public class LoginActivity extends AppCompatActivity {

    private KioskPreferences kioskPrefs;
    private Button btnAdmin, btnGuest;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        kioskPrefs = new KioskPreferences(this);

        btnAdmin = findViewById(R.id.btnAdmin);
        btnGuest = findViewById(R.id.btnGuest);

        btnAdmin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAdminPasswordDialog();
            }
        });

        btnGuest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loginAsGuest();
            }
        });
    }

    private void showAdminPasswordDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Admin Login");
        builder.setMessage("Enter admin password (default: admin123)");

        final EditText input = new EditText(this);
        input.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        builder.setView(input);

        builder.setPositiveButton("Login", (dialog, which) -> {
            String password = input.getText().toString();
            if (kioskPrefs.verifyAdminPassword(password)) {
                loginAsAdmin();
            } else {
                Toast.makeText(LoginActivity.this, "Invalid password", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    private void loginAsAdmin() {
        kioskPrefs.setGuestMode(false);
        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra("IS_ADMIN", true);
        startActivity(intent);
        finish();
    }

    private void loginAsGuest() {
        kioskPrefs.setGuestMode(true);
        Intent intent = new Intent(this, GuestKioskActivity.class);
        startActivity(intent);
        finish();
    }

    @Override
    public void onBackPressed() {
        // Disable back button on login screen
    }
}
