package com.example.libertiesevents;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

// admin writes the survey for one event
public class AdminSurveyActivity extends AppCompatActivity {

    String eventId;
    DatabaseReference db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_survey);

        eventId = getIntent().getStringExtra("eventId");
        ((TextView) findViewById(R.id.eventTitleView)).setText(getIntent().getStringExtra("eventTitle"));

        db = FirebaseDatabase.getInstance().getReference();

        // if a survey already exists, fill the boxes so the admin can edit it
        db.child("surveys").child(eventId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                Survey s = dataSnapshot.getValue(Survey.class);
                if (s != null) {
                    ((EditText) findViewById(R.id.surveyTitleText)).setText(s.title);
                    ((EditText) findViewById(R.id.q1Text)).setText(s.question1);
                    ((EditText) findViewById(R.id.q2Text)).setText(s.question2);
                    ((EditText) findViewById(R.id.q3Text)).setText(s.question3);
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
            }
        });

        // survey results: average for each question, plus comments
        db.child("surveyResponses").child(eventId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                int count = 0;
                int total1 = 0, total2 = 0, total3 = 0;
                String comments = "";

                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    SurveyResponse r = snapshot.getValue(SurveyResponse.class);
                    count++;
                    total1 += r.answer1;
                    total2 += r.answer2;
                    total3 += r.answer3;
                    comments += "- " + r.comment + "\n";
                }

                if (count > 0) {
                    ((TextView) findViewById(R.id.resultsView)).setText(
                            "Responses: " + count
                                    + "\nQ1 average: " + (total1 / (double) count)
                                    + "\nQ2 average: " + (total2 / (double) count)
                                    + "\nQ3 average: " + (total3 / (double) count)
                                    + "\n\nComments:\n" + comments);
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
            }
        });
    }

    // save survey button
    public void saveSurvey(View view) {
        Survey s = new Survey();
        s.title = ((EditText) findViewById(R.id.surveyTitleText)).getText().toString().trim();
        s.question1 = ((EditText) findViewById(R.id.q1Text)).getText().toString().trim();
        s.question2 = ((EditText) findViewById(R.id.q2Text)).getText().toString().trim();
        s.question3 = ((EditText) findViewById(R.id.q3Text)).getText().toString().trim();

        if (s.title.isEmpty() || s.question1.isEmpty() || s.question2.isEmpty() || s.question3.isEmpty()) {
            Toast.makeText(this, "Fill in the title and all 3 questions", Toast.LENGTH_SHORT).show();
            return;
        }

        db.child("surveys").child(eventId).setValue(s);
        Toast.makeText(this, "Survey saved", Toast.LENGTH_SHORT).show();
    }
}