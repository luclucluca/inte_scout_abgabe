package com.example.intescout.activity;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.intescout.R;

public class CreateIntellectualActivity extends AppCompatActivity {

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

        // Cancel button - go back to previous activity
        cancelButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Create button - validate and create intellectual
        createButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                createIntellectual();
            }
        });
    }

    private void createIntellectual() {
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

        // TODO: Add your logic to save the intellectual to database/API
        // For now, just show a success message
        Toast.makeText(this, "Akademiker created: " + firstName + " " + lastName, Toast.LENGTH_SHORT).show();

        // Go back to previous screen
        finish();
    }
}