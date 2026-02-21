package com.example.intescout.activity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.intescout.R;
import com.example.intescout.network.dto.AdminUser;

public class CreateUserActivity extends AppCompatActivity {

    private TextView titleTextView;
    private EditText legiIdEditText;
    private RadioGroup userTypeRadioGroup;
    private LinearLayout passwordContainer;
    private EditText passwordEditText;
    private EditText confirmPasswordEditText;
    private Button cancelButton;
    private Button createButton;
    private boolean isEditing = false;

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
        titleTextView = findViewById(R.id.titleTextView);
        legiIdEditText = findViewById(R.id.legiIdEditText);
        userTypeRadioGroup = findViewById(R.id.userTypeRadioGroup);
        passwordContainer = findViewById(R.id.passwordContainer);
        passwordEditText = findViewById(R.id.passwordEditText);
        confirmPasswordEditText = findViewById(R.id.confirmPasswordEditText);
        cancelButton = findViewById(R.id.cancelButton);
        createButton = findViewById(R.id.createButton);

        Object extra = getIntent().getSerializableExtra("user");
        if (extra instanceof AdminUser) {
            isEditing = true;
            AdminUser user = (AdminUser) extra;
            
            titleTextView.setText("Edit User");
            createButton.setText("Update User");
            legiIdEditText.setText(user.username);
            
            if (user.admin) {
                ((RadioButton)findViewById(R.id.adminRadio)).setChecked(true);
                passwordContainer.setVisibility(View.VISIBLE);
            } else {
                ((RadioButton)findViewById(R.id.regularUserRadio)).setChecked(true);
                passwordContainer.setVisibility(View.GONE);
            }
        }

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

        // Create button - validate and process user
        createButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                processUser();
            }
        });
    }

    private void processUser() {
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
        }

        // TODO: logic save/update the user to database/API
        String action = isEditing ? "updated" : "created";
        Toast.makeText(this, "User " + action + ": " + legiId + " (" + userType + ")", Toast.LENGTH_SHORT).show();

        // Go back to previous screen
        finish();
    }
}