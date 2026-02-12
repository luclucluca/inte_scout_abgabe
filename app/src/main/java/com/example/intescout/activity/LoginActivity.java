package com.example.intescout.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.intescout.R;
import com.example.intescout.network.RestCallback;
import com.example.intescout.network.RestClient;
import com.example.intescout.network.dto.LoginRequest;
import com.example.intescout.network.dto.LoginResponse;
import com.example.intescout.network.dto.StudentExists;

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

    // keep references to the login input fields so we can clear them when logging out
    private EditText editText;
    private EditText password;
    private CheckBox employee;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_login);
        var button = (Button) findViewById(R.id.loginbutton);
        editText = (EditText) findViewById(R.id.userId);
        password = (EditText) findViewById(R.id.password);
        employee = (CheckBox) findViewById(R.id.employee);

        // If this activity was launched with clear_fields, clear the inputs
        if (getIntent() != null && getIntent().getBooleanExtra("clear_fields", false)) {
            editText.setText("");
            password.setText("");
            employee.setChecked(false);
        }

        // Ensure password field is hidden when checkbox is not checked
        password.setVisibility(employee.isChecked() ? EditText.VISIBLE : EditText.GONE);

        // Set initial hint based on checkbox state
        editText.setHint(employee.isChecked() ? R.string.username : R.string.legi_kartennummer);

        // Toggle password visibility and hint when employee checkbox changes
        employee.setOnCheckedChangeListener((buttonView, isChecked) -> {
            password.setVisibility(isChecked ? EditText.VISIBLE : EditText.GONE);
            editText.setHint(isChecked ? R.string.username : R.string.legi_kartennummer);
        });

        // initialize the RestClient to point to the host machine when running in emulator
        // emulator: use 10.0.2.2 to reach host's localhost
        RestClient.init("http://10.0.2.2:3000");

        button.setOnClickListener(view -> {
            String id = editText.getText() != null ? editText.getText().toString().trim() : "";

            if (employee.isChecked()) {
                // employee login via POST /login
                String pwd = password.getText() != null ? password.getText().toString() : "";
                if (id.isEmpty() || pwd.isEmpty()) {
                    Toast.makeText(LoginActivity.this, "Username and password are required", Toast.LENGTH_SHORT).show();
                    return;
                }

                LoginRequest req = new LoginRequest(id, pwd);
                loginCall = RestClient.get().post("/login", req, LoginResponse.class, new RestCallback<LoginResponse>() {
                    @Override
                    public void onSuccess(LoginResponse result) {
                        runOnUiThread(() -> {
                            if (result != null && result.success && result.user != null) {
                                Toast.makeText(LoginActivity.this, "Welcome " + result.user.username, Toast.LENGTH_SHORT).show();

                                // persist employee login flag & username
                                SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
                                prefs.edit()
                                        .putBoolean(PREF_IS_EMPLOYEE, true)
                                        .putString(PREF_EMPLOYEE_USERNAME, result.user.username)
                                        .apply();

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
                        runOnUiThread(() -> {
                            String friendly = t == null ? "Unknown error" : t.getMessage();
                            // Try to parse JSON error body if present e.g. HTTP 400: {"error":"..."}
                            if (friendly != null) {
                                int brace = friendly.indexOf('{');
                                if (brace >= 0) {
                                    try {
                                        JSONObject obj = new JSONObject(friendly.substring(brace));
                                        if (obj.has("error")) friendly = obj.getString("error");
                                        else if (obj.has("message")) friendly = obj.getString("message");
                                    } catch (Exception ex) {
                                        // ignore parse errors
                                    }
                                }
                            }
                            Toast.makeText(LoginActivity.this, "Login error: " + friendly, Toast.LENGTH_LONG).show();
                        });
                    }
                });

                return; // skip student path
            }

            // Non-employee: existing student id flow
            if (id.isEmpty()) {
                Toast.makeText(LoginActivity.this, "Please enter an ID", Toast.LENGTH_SHORT).show();
                return;
            }

            // When a non-employee logs in, clear any previous employee flag
            SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
            prefs.edit().putBoolean(PREF_IS_EMPLOYEE, false).remove(PREF_EMPLOYEE_USERNAME).apply();

            String encodedId;
            try {
                encodedId = URLEncoder.encode(id, StandardCharsets.UTF_8);
            } catch (Exception e) {
                encodedId = id; // fallback (UTF-8 should be supported)
            }

            String path = "/students/" + encodedId + "/exists";

            // Request /students/:id/exists and parse into StudentExists
            studentCall = RestClient.get().get(path, StudentExists.class, new RestCallback<StudentExists>() {
                @Override
                public void onSuccess(StudentExists result) {
                    runOnUiThread(() -> {
                        if (result != null && result.exists) {
                            Toast.makeText(LoginActivity.this, "Found student: " + result.id, Toast.LENGTH_SHORT).show();

                            var intent = new Intent(LoginActivity.this, SearchActivity.class);
                            // store returned id in the intent extras for later use
                            intent.putExtra("student_id", result.id);
                            startActivity(intent);
                        } else {
                            Toast.makeText(LoginActivity.this, "Student not found", Toast.LENGTH_SHORT).show();
                        }
                    });
                }

                @Override
                public void onError(Throwable t) {
                    runOnUiThread(() -> Toast.makeText(LoginActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_LONG).show());
                }
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (studentCall != null && !studentCall.isCanceled()) studentCall.cancel();
        if (loginCall != null && !loginCall.isCanceled()) loginCall.cancel();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        // If another activity requests clearing the login fields (logout), do so
        if (intent != null && intent.getBooleanExtra("clear_fields", false)) {
            if (editText != null) editText.setText("");
            if (password != null) password.setText("");
            if (employee != null) employee.setChecked(false);
        }
    }
}