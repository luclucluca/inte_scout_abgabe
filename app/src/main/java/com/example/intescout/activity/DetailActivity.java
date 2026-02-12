package com.example.intescout.activity;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.intescout.R;
import com.example.intescout.network.dto.Person;

public class DetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        Person person = (Person) getIntent().getSerializableExtra("person");
        if (person == null) {
            finish();
            return;
        }

        ImageView imagePerson = findViewById(R.id.imagePerson);
        TextView textName = findViewById(R.id.textName);
        TextView textBorn = findViewById(R.id.textBorn);
        TextView textDied = findViewById(R.id.textDied);
        TextView textCitizenship = findViewById(R.id.textCitizenship);
        TextView textEducation = findViewById(R.id.textEducation);
        TextView textKnownFor = findViewById(R.id.textKnownFor);
        TextView textFields = findViewById(R.id.textFields);

        imagePerson.setImageResource(R.drawable.intelscout); // placeholder

        textName.setText(person.name);
        textBorn.setText(person.born);
        textDied.setText(person.died);
        textCitizenship.setText(person.citizenship);
        textEducation.setText(person.education);
        textKnownFor.setText(person.knownFor);
        textFields.setText(person.fields);
    }
}
