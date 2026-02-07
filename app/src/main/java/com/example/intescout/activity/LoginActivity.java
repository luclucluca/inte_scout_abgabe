package com.example.intescout.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.intescout.R;
import com.example.intescout.network.RestCallback;
import com.example.intescout.network.RestClient;
import com.example.intescout.network.dto.StudentExists;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import okhttp3.Call;

public class LoginActivity extends AppCompatActivity {

    private Call studentCall;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_login);
        var button = (Button) findViewById(R.id.loginbutton);
        var editText = (EditText) findViewById(R.id.editTextNumber);

        // initialize the RestClient to point to the host machine when running in emulator
        // emulator: use 10.0.2.2 to reach host's localhost
        RestClient.init("http://10.0.2.2:3000");

        button.setOnClickListener(view -> {
            String id = editText.getText() != null ? editText.getText().toString().trim() : "";
            if (id.isEmpty()) {
                Toast.makeText(LoginActivity.this, "Please enter an ID", Toast.LENGTH_SHORT).show();
                return;
            }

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
    }
}