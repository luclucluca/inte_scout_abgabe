package com.example.intescout.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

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
import java.util.List;

import okhttp3.Call;

public class ResultActivity extends AppCompatActivity {

    private ResultAdapter adapter;
    private final List<Person> resultItems = new ArrayList<>();
    private EditText editTextSearch;
    private Call searchCall;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        RecyclerView recyclerView = findViewById(R.id.recyclerResults);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new ResultAdapter(resultItems, person -> {
            Intent intent = new Intent(this, DetailActivity.class);
            intent.putExtra("person", person);
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);

        editTextSearch = findViewById(R.id.editTextSearch);
        String passedQuery = getIntent() != null ? getIntent().getStringExtra("query") : null;
        if (passedQuery != null) editTextSearch.setText(passedQuery);

        ImageButton searchButton = findViewById(R.id.searchButton);
        searchButton.setOnClickListener(v -> performSearch());

        // If search results were passed in the intent, use them. Otherwise fall back to dummy data.
        Object extra = getIntent() != null ? getIntent().getSerializableExtra("results") : null;
        if (extra instanceof ArrayList) {
            ArrayList<?> raw = (ArrayList<?>) extra;
            // handle different inner types (Person from app or Author from network)
            if (!raw.isEmpty()) {
                Object first = raw.get(0);
                try {
                    resultItems.clear();
                    if (first instanceof Person) {
                        @SuppressWarnings("unchecked")
                        ArrayList<Person> passed = (ArrayList<Person>) raw;
                        resultItems.addAll(passed);
                    } else if (first instanceof Author) {
                        for (Object o : raw) {
                            Author a = (Author) o;
                            Person p = new Person();
                            p.id = a.id;
                            p.name = a.name;
                            p.born = a.born;
                            p.died = a.died;
                            p.citizenship = a.citizenship;
                            p.education = a.education;
                            p.knownFor = a.knownFor;
                            p.fields = a.fields;
                            resultItems.add(p);
                        }
                    } else {
                        // unknown element type; fallback
                        //loadDummyResults();
                        return;
                    }

                    adapter.notifyDataSetChanged();
                    Toast.makeText(this, "Showing " + resultItems.size() + " result(s)", Toast.LENGTH_SHORT).show();
                } catch (ClassCastException e) {
                    // fallback to dummy
                }
            } else {
                // empty list
                resultItems.clear();
                adapter.notifyDataSetChanged();
                Toast.makeText(this, "No results", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void performSearch() {
        String q = editTextSearch.getText() != null ? editTextSearch.getText().toString().trim() : "";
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

        if (searchCall != null && !searchCall.isCanceled()) searchCall.cancel();

        searchCall = RestClient.get().get("/authors/search?name=" + encoded, AuthorSearchResponse.class, new RestCallback<AuthorSearchResponse>() {
            @Override
            public void onSuccess(AuthorSearchResponse result) {
                runOnUiThread(() -> {
                    if (result == null || result.results == null) {
                        Toast.makeText(ResultActivity.this, "No results", Toast.LENGTH_SHORT).show();
                        resultItems.clear();
                        adapter.notifyDataSetChanged();
                        return;
                    }

                    resultItems.clear();
                    for (Author a : Arrays.asList(result.results)) {
                        Person p = new Person();
                        p.id = a.id;
                        p.name = a.name;
                        p.born = a.born;
                        p.died = a.died;
                        p.citizenship = a.citizenship;
                        p.education = a.education;
                        p.knownFor = a.knownFor;
                        p.fields = a.fields;
                        resultItems.add(p);
                    }
                    adapter.notifyDataSetChanged();
                    Toast.makeText(ResultActivity.this, "Showing " + resultItems.size() + " result(s)", Toast.LENGTH_SHORT).show();
                });
            }

            @Override
            public void onError(Throwable t) {
                runOnUiThread(() -> Toast.makeText(ResultActivity.this, "Search error: " + (t == null ? "unknown" : t.getMessage()), Toast.LENGTH_LONG).show());
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (searchCall != null && !searchCall.isCanceled()) searchCall.cancel();
    }
}
