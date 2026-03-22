package com.example.intescout.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.intescout.R;
import com.example.intescout.network.RestCallback;
import com.example.intescout.network.RestClient;
import com.example.intescout.network.UserRepository;
import com.example.intescout.network.dto.AdminUser;
import com.example.intescout.network.dto.Student;

import okhttp3.Call;

public class AdminActivity extends AppCompatActivity {

    private AdminAdapter adapter;
    private Call adminsCall;
    private Call studentsCall;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // RecyclerView setup
        RecyclerView recyclerView = findViewById(R.id.usersRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AdminAdapter(user -> {
            Intent intent = new Intent(AdminActivity.this, CreateUserActivity.class);
            intent.putExtra("user", user);
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);

        // Connect Create User button to CreateUserActivity
        Button createUserButton = findViewById(R.id.createUserButton);
        createUserButton.setOnClickListener(view -> {
            Intent intent = new Intent(AdminActivity.this, CreateUserActivity.class);
            startActivity(intent);
        });

        // Load admins and students from API
        loadAdmins();
        loadStudents();
    }

    private void loadAdmins() {
        String path = "/admins";
        adminsCall = RestClient.get().get(path, AdminUser[].class, new RestCallback<AdminUser[]>() {
            @Override
            public void onSuccess(AdminUser[] result) {
                runOnUiThread(() -> {
                    if (result == null) {
                        Toast.makeText(AdminActivity.this, "No admins found", Toast.LENGTH_SHORT).show();
                        adapter.setItems(null);
                        return;
                    }
                    // convert array to list and update adapter
                    java.util.List<AdminUser> list = java.util.Arrays.asList(result);
                    adapter.setItems(list);
                });
            }

            @Override
            public void onError(Throwable t) {
                runOnUiThread(() -> Toast.makeText(AdminActivity.this, "Error loading admins: " + (t == null ? "unknown" : t.getMessage()), Toast.LENGTH_LONG).show());
            }
        });
    }

    private void loadStudents() {
        studentsCall = UserRepository.listStudents(new RestCallback<Student[]>() {
            @Override
            public void onSuccess(Student[] result) {
                runOnUiThread(() -> {
                    java.util.List<Student> list = result != null ? java.util.Arrays.asList(result) : null;
                    adapter.setStudents(list);
                });
            }

            @Override
            public void onError(Throwable t) {
                runOnUiThread(() -> Toast.makeText(AdminActivity.this, "Error loading students: " + (t == null ? "unknown" : t.getMessage()), Toast.LENGTH_LONG).show());
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (adminsCall != null && !adminsCall.isCanceled()) adminsCall.cancel();
        if (studentsCall != null && !studentsCall.isCanceled()) studentsCall.cancel();
    }
}