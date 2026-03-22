package com.example.intescout.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.intescout.R;
import com.example.intescout.network.RestCallback;
import com.example.intescout.network.RestClient;
import com.example.intescout.network.dto.LoginRequest;
import com.example.intescout.network.dto.LoginResponse;
import com.example.intescout.network.dto.StudentExists;
import com.google.android.material.button.MaterialButtonToggleGroup;

import org.json.JSONObject;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import okhttp3.Call;

public class LoginActivity extends AppCompatActivity {

    private Call studentCall;
    private Call loginCall;
    private static final String PREFS = "inte_scout_prefs";
    private static final String PREF_IS_EMPLOYEE = "is_employee";
    private static final String PREF_EMPLOYEE_USERNAME = "employee_username";

    private EditText userIdEditText;
    private EditText passwordEditText;
    private MaterialButtonToggleGroup toggleGroup;
    private boolean isAdminMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        Button loginButton = findViewById(R.id.loginbutton);
        userIdEditText = findViewById(R.id.userId);
        passwordEditText = findViewById(R.id.password);
        toggleGroup = findViewById(R.id.toggleGroup);

        toggleGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                isAdminMode = (checkedId == R.id.adminButton);
                updateUiState();
            }
        });

        updateUiState();

        if (getIntent() != null && getIntent().getBooleanExtra("clear_fields", false)) {
            clearFields();
        }

        RestClient.init("https://caecal-troublously-cecil.ngrok-free.dev");

        loginButton.setOnClickListener(view -> handleLogin());
    }

    private void updateUiState() {
        passwordEditText.setVisibility(isAdminMode ? View.VISIBLE : View.GONE);
        userIdEditText.setHint(isAdminMode ? R.string.username : R.string.legi_kartennummer);
    }

    private void clearFields() {
        userIdEditText.setText("");
        passwordEditText.setText("");
        toggleGroup.check(R.id.studentButton);
        isAdminMode = false;
        updateUiState();
    }

    private void handleLogin() {
        String id = userIdEditText.getText().toString().trim();

        if (isAdminMode) {
            String pwd = passwordEditText.getText().toString();
            if (id.isEmpty() || pwd.isEmpty()) {
                Toast.makeText(this, "Username and password required", Toast.LENGTH_SHORT).show();
                return;
            }
            performAdminLogin(id, pwd);
        } else {
            if (id.isEmpty()) {
                Toast.makeText(this, "Please enter Legi ID", Toast.LENGTH_SHORT).show();
                return;
            }
            performStudentLogin(id);
        }
    }

    private void performAdminLogin(String username, String password) {
        LoginRequest req = new LoginRequest(username, password);
        loginCall = RestClient.get().post("/login", req, LoginResponse.class, new RestCallback<LoginResponse>() {
            @Override
            public void onSuccess(LoginResponse result) {
                runOnUiThread(() -> {
                    if (result != null && result.success && result.user != null) {
                        saveEmployeePrefs(result.user.username);
                        Intent intent = new Intent(LoginActivity.this, SearchActivity.class);
                        intent.putExtra("employee_username", result.user.username);
                        startActivity(intent);
                    } else {
                        Toast.makeText(LoginActivity.this, "Login failed", Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onError(Throwable t) {
                runOnUiThread(() -> handleApiError(t));
            }
        });
    }

    private void performStudentLogin(String id) {
        getSharedPreferences(PREFS, MODE_PRIVATE).edit().putBoolean(PREF_IS_EMPLOYEE, false).apply();

        String encodedId;
        try {
            encodedId = URLEncoder.encode(id, StandardCharsets.UTF_8);
        } catch (Exception e) {
            encodedId = id;
        }

        studentCall = RestClient.get().get("/students/" + encodedId + "/exists", StudentExists.class, new RestCallback<StudentExists>() {
            @Override
            public void onSuccess(StudentExists result) {
                runOnUiThread(() -> {
                    if (result != null && result.exists) {
                        Intent intent = new Intent(LoginActivity.this, SearchActivity.class);
                        intent.putExtra("student_id", result.id);
                        startActivity(intent);
                    } else {
                        Toast.makeText(LoginActivity.this, "Student not found", Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onError(Throwable t) {
                runOnUiThread(() -> {
                    Log.e("RestClient", "Connection error", t);  // add this
                    Toast.makeText(LoginActivity.this, "Error: " + t.getClass().getSimpleName() + " - " + t.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private void saveEmployeePrefs(String username) {
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        prefs.edit()
                .putBoolean(PREF_IS_EMPLOYEE, true)
                .putString(PREF_EMPLOYEE_USERNAME, username)
                .apply();
    }

    private void handleApiError(Throwable t) {
        String friendly = t == null ? "Unknown error" : t.getMessage();
        if (friendly != null && friendly.contains("{")) {
            try {
                JSONObject obj = new JSONObject(friendly.substring(friendly.indexOf('{')));
                friendly = obj.optString("error", obj.optString("message", friendly));
            } catch (Exception ignored) {}
        }
        Toast.makeText(this, "Login error: " + friendly, Toast.LENGTH_LONG).show();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        if (intent != null && intent.getBooleanExtra("clear_fields", false)) {
            clearFields();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (studentCall != null) studentCall.cancel();
        if (loginCall != null) loginCall.cancel();
    }
}