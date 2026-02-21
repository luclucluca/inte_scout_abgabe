package com.example.intescout.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.intescout.R;
import com.example.intescout.network.dto.Author;

public class CreateIntellectualActivity extends AppCompatActivity {

    private TextView titleTextView;
    private EditText firstNameEditText;
    private EditText lastNameEditText;
    private RadioGroup genderRadioGroup;
    private EditText birthDateEditText;
    private EditText deathDateEditText;
    private EditText fieldEditText;
    private Spinner typeSpinner;
    private EditText worksEditText;
    private EditText notesEditText;
    private Button cancelButton;
    private Button createButton;
    private boolean isEditing = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_create_intellectual);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize views
        titleTextView = findViewById(R.id.titleTextView);
        firstNameEditText = findViewById(R.id.firstNameEditText);
        lastNameEditText = findViewById(R.id.lastNameEditText);
        genderRadioGroup = findViewById(R.id.genderRadioGroup);
        birthDateEditText = findViewById(R.id.birthDateEditText);
        deathDateEditText = findViewById(R.id.deathDateEditText);
        fieldEditText = findViewById(R.id.fieldEditText);
        typeSpinner = findViewById(R.id.typeSpinner);
        worksEditText = findViewById(R.id.worksEditText);
        notesEditText = findViewById(R.id.notesEditText);
        cancelButton = findViewById(R.id.cancelButton);
        createButton = findViewById(R.id.createButton);

        // Set up the spinner with intellectual types
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.intellectual_types, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        typeSpinner.setAdapter(adapter);

        // If an Author object was passed, prefill fields for editing
        Intent intent = getIntent();
        if (intent != null) {
            Object extra = intent.getSerializableExtra("author");
            if (extra instanceof Author) {
                isEditing = true;
                Author a = (Author) extra;
                
                titleTextView.setText(R.string.edit_intellectual);
                createButton.setText(R.string.update_intellectual);

                // try to split name into first/last
                if (a.name != null && !a.name.isEmpty()) {
                    String[] parts = a.name.split(" ");
                    if (parts.length == 1) {
                        firstNameEditText.setText(parts[0]);
                    } else if (parts.length >= 2) {
                        firstNameEditText.setText(parts[0]);
                        StringBuilder rest = new StringBuilder();
                        for (int i = 1; i < parts.length; i++) {
                            if (i > 1) rest.append(' ');
                            rest.append(parts[i]);
                        }
                        lastNameEditText.setText(rest.toString());
                    }
                }

                if (a.born != null) birthDateEditText.setText(a.born);
                if (a.died != null) deathDateEditText.setText(a.died);
                if (a.fields != null) fieldEditText.setText(a.fields);
                if (a.knownFor != null) worksEditText.setText(a.knownFor);
                if (a.education != null) notesEditText.setText(a.education);
            }
        }

        // Cancel button - go back to previous activity
        cancelButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Create/Update button - validate and process
        createButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                processIntellectual();
            }
        });
    }

    private void processIntellectual() {
        String firstName = firstNameEditText.getText().toString().trim();
        String lastName = lastNameEditText.getText().toString().trim();
        String birthDate = birthDateEditText.getText().toString().trim();
        String deathDate = deathDateEditText.getText().toString().trim();
        String field = fieldEditText.getText().toString().trim();
        String type = typeSpinner.getSelectedItem().toString();
        String works = worksEditText.getText().toString().trim();
        String notes = notesEditText.getText().toString().trim();

        // Validate required fields
        if (firstName.isEmpty()) {
            firstNameEditText.setError("First name is required");
            firstNameEditText.requestFocus();
            return;
        }

        if (lastName.isEmpty()) {
            lastNameEditText.setError("Last name is required");
            lastNameEditText.requestFocus();
            return;
        }

        int selectedGenderId = genderRadioGroup.getCheckedRadioButtonId();
        if (selectedGenderId == -1) {
            Toast.makeText(this, "Please select a gender", Toast.LENGTH_SHORT).show();
            return;
        }

        String gender;
        if (selectedGenderId == R.id.maleRadio) {
            gender = "m";
        } else if (selectedGenderId == R.id.femaleRadio) {
            gender = "f";
        } else {
            gender = "d";
        }

        if (birthDate.isEmpty()) {
            birthDateEditText.setError("Birth date is required");
            birthDateEditText.requestFocus();
            return;
        }

        if (field.isEmpty()) {
            fieldEditText.setError("Field is required");
            fieldEditText.requestFocus();
            return;
        }

        // TODO: Add your logic to save/update the intellectual to database/API
        String action = isEditing ? "updated" : "created";
        Toast.makeText(this, "Akademiker " + action + ": " + firstName + " " + lastName, Toast.LENGTH_SHORT).show();

        // Go back to previous screen
        finish();
    }
}