package com.example.intescout.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.intescout.R;
import com.example.intescout.network.dto.Author;
import com.example.intescout.network.dto.Person;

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
                        loadDummyResults();
                        return;
                    }

                    adapter.notifyDataSetChanged();
                    Toast.makeText(this, "Showing " + resultItems.size() + " result(s)", Toast.LENGTH_SHORT).show();
                } catch (ClassCastException e) {
                    // fallback to dummy
                    loadDummyResults();
                }
            } else {
                // empty list
                resultItems.clear();
                adapter.notifyDataSetChanged();
                Toast.makeText(this, "No results", Toast.LENGTH_SHORT).show();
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
