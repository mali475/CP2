package com.example.cp2;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;

public class AccountOptionsActivity extends AppCompatActivity {

    private TextView tvTitle;
    private TextInputEditText etEmail;
    private Button btnDelete, btnChangePassword, btnBack;
    private DataBaseHelper dbHelper;
    private String action;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_account_options);

        // Initialize database helper
        dbHelper = new DataBaseHelper(this);

        // Initialize views
        tvTitle = findViewById(R.id.tvTitle);
        etEmail = findViewById(R.id.etEmail);
        btnDelete = findViewById(R.id.btnDelete);
        btnChangePassword = findViewById(R.id.btnChangePassword);
        btnBack = findViewById(R.id.btnBack);

        // Get action from intent
        action = getIntent().getStringExtra("ACTION");

        // Setup UI based on action
        if ("DELETE".equals(action)) {
            tvTitle.setText("Delete Account");
            btnDelete.setVisibility(View.VISIBLE);
            btnChangePassword.setVisibility(View.GONE);
        } else if ("CHANGE_PASSWORD".equals(action)) {
            tvTitle.setText("Change Password");
            btnDelete.setVisibility(View.GONE);
            btnChangePassword.setVisibility(View.VISIBLE);
        }

        // Delete button click
        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                deleteAccount();
            }
        });

        // Change password button click
        btnChangePassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                changePassword();
            }
        });

        // Back button click
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void deleteAccount() {
        String email = etEmail.getText().toString().trim();

        // Validate email
        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Email is required");
            etEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Please enter a valid email");
            etEmail.requestFocus();
            return;
        }

        // Check if email exists
        if (!dbHelper.checkEmail(email)) {
            Toast.makeText(this, "Account not found", Toast.LENGTH_SHORT).show();
            return;
        }

        // Confirm deletion
        new AlertDialog.Builder(this)
                .setTitle("Delete Account")
                .setMessage("Are you sure you want to delete your account? This action cannot be undone.")
                .setPositiveButton("Delete", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        boolean isDeleted = dbHelper.deleteAccount(email);
                        if (isDeleted) {
                            Toast.makeText(AccountOptionsActivity.this,
                                    "Account deleted successfully", Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent(AccountOptionsActivity.this, SignUpActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                        } else {
                            Toast.makeText(AccountOptionsActivity.this,
                                    "Failed to delete account", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void changePassword() {
        String email = etEmail.getText().toString().trim();

        // Validate email
        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Email is required");
            etEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Please enter a valid email");
            etEmail.requestFocus();
            return;
        }

        // Check if email exists
        if (!dbHelper.checkEmail(email)) {
            Toast.makeText(this, "Account not found", Toast.LENGTH_SHORT).show();
            return;
        }

        // Show dialog to enter new password
        showNewPasswordDialog(email);
    }

    private void showNewPasswordDialog(final String email) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Enter New Password");

        // Create EditText for new password
        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        input.setHint("New Password");
        builder.setView(input);

        builder.setPositiveButton("Change", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String newPassword = input.getText().toString().trim();

                if (TextUtils.isEmpty(newPassword)) {
                    Toast.makeText(AccountOptionsActivity.this,
                            "Password cannot be empty", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (newPassword.length() < 6) {
                    Toast.makeText(AccountOptionsActivity.this,
                            "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
                    return;
                }

                boolean isChanged = dbHelper.changePassword(email, newPassword);
                if (isChanged) {
                    Toast.makeText(AccountOptionsActivity.this,
                            "Password changed successfully", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(AccountOptionsActivity.this,
                            "Failed to change password", Toast.LENGTH_SHORT).show();
                }
            }
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }
}