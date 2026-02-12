package com.example.intescout.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.intescout.R;
import com.example.intescout.network.RestCallback;
import com.example.intescout.network.RestClient;
import com.example.intescout.network.dto.Author;
import com.example.intescout.network.dto.AuthorSearchResponse;
import com.example.intescout.network.dto.Person;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;

import okhttp3.Call;

public class SearchActivity extends AppCompatActivity {

    private Call searchCall;
    private static final String PREFS = "inte_scout_prefs";
    private static final String PREF_IS_EMPLOYEE = "is_employee";
    private static final String PREF_EMPLOYEE_USERNAME = "employee_username";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_search);

        String studentId = getIntent() != null ? getIntent().getStringExtra("student_id") : null;
        if (studentId != null && !studentId.isEmpty()) {
            Toast.makeText(this, "Logged in as: " + studentId, Toast.LENGTH_SHORT).show();
        }

        // Initialize top-right buttons
        ImageButton settingsButton = findViewById(R.id.settingsButton);
        ImageButton userProfileButton = findViewById(R.id.userProfileButton);
        ImageButton logoutButton = findViewById(R.id.logout);

        // Show these buttons only if an employee is logged in
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        boolean isEmployee = prefs.getBoolean(PREF_IS_EMPLOYEE, false);
        if (!isEmployee) {
            settingsButton.setVisibility(ImageButton.GONE);
            userProfileButton.setVisibility(ImageButton.GONE);
        } else {
            settingsButton.setVisibility(ImageButton.VISIBLE);
            userProfileButton.setVisibility(ImageButton.VISIBLE);
        }

        // Logout button -> clear employee prefs and return to LoginActivity, clearing login fields
        logoutButton.setOnClickListener(view -> {
            SharedPreferences p = getSharedPreferences(PREFS, MODE_PRIVATE);
            p.edit().putBoolean(PREF_IS_EMPLOYEE, false).remove(PREF_EMPLOYEE_USERNAME).apply();

            Intent intent = new Intent(SearchActivity.this, LoginActivity.class);
            intent.putExtra("clear_fields", true);
            // Bring existing LoginActivity to front (if present) and deliver intent to onNewIntent
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        // Settings button -> AdminActivity
        settingsButton.setOnClickListener(view -> {
            Intent intent = new Intent(SearchActivity.this, AdminActivity.class);
            startActivity(intent);
        });

        // User Profile button -> BibliothekActivity
        userProfileButton.setOnClickListener(view -> {
            Intent intent = new Intent(SearchActivity.this, BibliothekActivity.class);
            startActivity(intent);
        });

        // Existing search functionality
        var editText = (EditText) findViewById(R.id.editTextText);
        var button = (ImageButton) findViewById(R.id.searchButton);
        button.setOnClickListener(view->{
            String q = editText.getText() != null ? editText.getText().toString().trim() : "";
            if (q.isEmpty()) {
                Toast.makeText(this, "Please enter a search term", Toast.LENGTH_SHORT).show();
                return;
            }

            String encoded;
            try {
                encoded = URLEncoder.encode(q, StandardCharsets.UTF_8.name());
            } catch (Exception e) {
                encoded = q;
            }

            String path = "/authors/search?name=" + encoded;

            // perform network request
            searchCall = RestClient.get().get(path, AuthorSearchResponse.class, new RestCallback<AuthorSearchResponse>() {
                @Override
                public void onSuccess(AuthorSearchResponse result) {
                    runOnUiThread(() -> {
                        if (result == null || result.results == null) {
                            Toast.makeText(SearchActivity.this, "No results", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        ArrayList<Author> list = new ArrayList<>(Arrays.asList(result.results));

                        // Map network Author -> app Person model
                        ArrayList<Person> persons = new ArrayList<>();
                        for (Author a : list) {
                            Person p = new Person();
                            p.id = a.id; // add id to Person model later if necessary
                            p.name = a.name;
                            p.born = a.born;
                            p.died = a.died;
                            p.citizenship = a.citizenship;
                            p.education = a.education;
                            p.knownFor = a.knownFor;
                            p.fields = a.fields;
                            persons.add(p);
                        }

                        Intent intent = new Intent(SearchActivity.this, ResultActivity.class);
                        // pass results as a Serializable ArrayList<Person>
                        intent.putExtra("results", persons);
                        intent.putExtra("query", result.query);
                        intent.putExtra("count", result.count);

                        startActivity(intent);
                    });
                }

                @Override
                public void onError(Throwable t) {
                    runOnUiThread(() -> Toast.makeText(SearchActivity.this, "Search error: " + t.getMessage(), Toast.LENGTH_LONG).show());
                }
            });
        });

    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (searchCall != null && !searchCall.isCanceled()) searchCall.cancel();
    }
}