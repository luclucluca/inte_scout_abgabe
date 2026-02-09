package com.example.intescout.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.intescout.R;

import java.util.ArrayList;
import java.util.List;

public class ResultActivity extends AppCompatActivity {

    private ResultAdapter adapter;
    private final List<Person> resultItems = new ArrayList<>();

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

        ImageButton searchButton = findViewById(R.id.searchButton);
        searchButton.setOnClickListener(v -> loadDummyResults());

        // If search results were passed in the intent, use them. Otherwise fall back to dummy data.
        Object extra = getIntent() != null ? getIntent().getSerializableExtra("results") : null;
        if (extra instanceof ArrayList) {
            try {
                @SuppressWarnings("unchecked")
                ArrayList<Person> passed = (ArrayList<Person>) extra;
                resultItems.clear();
                resultItems.addAll(passed);
                adapter.notifyDataSetChanged();
            } catch (ClassCastException e) {
                // fallback to dummy
                loadDummyResults();
            }
        } else {
            loadDummyResults();
        }
    }

    private void loadDummyResults() {
        resultItems.clear();

        Person einstein = new Person();
        einstein.name = "Albert Einstein";
        einstein.born = "14 March 1879, Ulm, Kingdom of Württemberg, German Empire";
        einstein.died = "18 April 1955, Princeton, New Jersey, U.S.";
        einstein.citizenship = "German, Swiss, American";
        einstein.education = "ETH Zürich; University of Zürich";
        einstein.knownFor = "Theory of relativity; photoelectric effect; E = mc²";
        einstein.fields = "Physics, philosophy of science";
        resultItems.add(einstein);

        adapter.notifyDataSetChanged();
    }
}
