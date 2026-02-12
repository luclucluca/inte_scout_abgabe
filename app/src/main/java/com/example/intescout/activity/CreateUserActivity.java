package com.example.intescout.activity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.intescout.R;

public class CreateUserActivity extends AppCompatActivity {

    private EditText legiIdEditText;
    private RadioGroup userTypeRadioGroup;
    private LinearLayout passwordContainer;
    private EditText passwordEditText;
    private EditText confirmPasswordEditText;
    private Button cancelButton;
    private Button createButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_create_user);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize views
        legiIdEditText = findViewById(R.id.legiIdEditText);
        userTypeRadioGroup = findViewById(R.id.userTypeRadioGroup);
        passwordContainer = findViewById(R.id.passwordContainer);
        passwordEditText = findViewById(R.id.passwordEditText);
        confirmPasswordEditText = findViewById(R.id.confirmPasswordEditText);
        cancelButton = findViewById(R.id.cancelButton);
        createButton = findViewById(R.id.createButton);

        // Set up RadioGroup listener to show/hide password fields
        userTypeRadioGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if (checkedId == R.id.biblioMitarbeitendeRadio || checkedId == R.id.adminRadio) {
                    // Show password fields for Biblio or Admin
                    passwordContainer.setVisibility(View.VISIBLE);
                } else {
                    // Hide password fields for Regular User
                    passwordContainer.setVisibility(View.GONE);
                    // Clear password fields when hidden
                    passwordEditText.setText("");
                    confirmPasswordEditText.setText("");
                }
            }
        });

        // Cancel button - go back to previous activity
        cancelButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Create button - validate and create user
        createButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                createUser();
            }
        });
    }

    private void createUser() {
        String legiId = legiIdEditText.getText().toString().trim();
        int selectedTypeId = userTypeRadioGroup.getCheckedRadioButtonId();

        // Validate Legi ID
        if (legiId.isEmpty()) {
            legiIdEditText.setError("Please enter Legi ID");
            legiIdEditText.requestFocus();
            return;
        }

        // Determine user type
        String userType;
        boolean requiresPassword = false;

        if (selectedTypeId == R.id.regularUserRadio) {
            userType = "Regular User";
        } else if (selectedTypeId == R.id.biblioMitarbeitendeRadio) {
            userType = "Bibliotheks Mitarbeitende";
            requiresPassword = true;
        } else if (selectedTypeId == R.id.adminRadio) {
            userType = "Admin";
            requiresPassword = true;
        } else {
            Toast.makeText(this, "Please select a user type", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validate password if required
        if (requiresPassword) {
            String password = passwordEditText.getText().toString();
            String confirmPassword = confirmPasswordEditText.getText().toString();

            if (password.isEmpty()) {
                passwordEditText.setError("Please enter password");
                passwordEditText.requestFocus();
                return;
            }

            if (confirmPassword.isEmpty()) {
                confirmPasswordEditText.setError("Please confirm password");
                confirmPasswordEditText.requestFocus();
                return;
            }

            if (!password.equals(confirmPassword)) {
                confirmPasswordEditText.setError("Passwords do not match");
                confirmPasswordEditText.requestFocus();
                return;
            }

            // Password is valid - create user with password
            // TODO: Add your user creation logic here
            Toast.makeText(this, "User created: " + legiId + " (" + userType + ")", Toast.LENGTH_SHORT).show();
        } else {
            // No password required - create regular user
            // TODO: Add your user creation logic here
            Toast.makeText(this, "User created: " + legiId + " (" + userType + ")", Toast.LENGTH_SHORT).show();
        }

        // Go back to previous screen
        finish();
    }
}