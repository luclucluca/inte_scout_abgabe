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
import com.example.intescout.network.dto.Author;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import okhttp3.Call;

public class BibliothekActivity extends AppCompatActivity {

    private Call authorsCall;
    private AuthorAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_bibliothek);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Connect Create Akademiker button to CreateIntellectualActivity
        Button createAkademikerButton = findViewById(R.id.createAkademikerButton);
        createAkademikerButton.setOnClickListener(view -> {
            Intent intent = new Intent(BibliothekActivity.this, CreateIntellectualActivity.class);
            startActivity(intent);
        });

        // RecyclerView setup for authors
        RecyclerView recyclerView = findViewById(R.id.akademikerRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AuthorAdapter(author -> {
            // On click -> open CreateIntellectualActivity with author to edit
            Intent intent = new Intent(BibliothekActivity.this, CreateIntellectualActivity.class);
            intent.putExtra("author", author);
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);

        loadAuthors();
    }

    private void loadAuthors() {
        String path = "/authors";
        authorsCall = RestClient.get().get(path, Author[].class, new RestCallback<Author[]>() {
            @Override
            public void onSuccess(Author[] result) {
                runOnUiThread(() -> {
                    List<Author> list = result != null ? Arrays.asList(result) : new ArrayList<>();
                    adapter.setItems(list);
                });
            }

            @Override
            public void onError(Throwable t) {
                runOnUiThread(() -> Toast.makeText(BibliothekActivity.this, "Error loading authors: " + (t == null ? "unknown" : t.getMessage()), Toast.LENGTH_LONG).show());
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (authorsCall != null && !authorsCall.isCanceled()) authorsCall.cancel();
    }
}