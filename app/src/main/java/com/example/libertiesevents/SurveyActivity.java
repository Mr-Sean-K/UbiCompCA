package com.example.libertiesevents;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

// user answers the admin's survey for one event.
public class SurveyActivity extends AppCompatActivity {

    String eventId;
    DatabaseReference db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_survey);

        eventId = getIntent().getStringExtra("eventId");
        db = FirebaseDatabase.getInstance().getReference();

        // load the admin's questions
        db.child("surveys").child(eventId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                Survey s = dataSnapshot.getValue(Survey.class);
                if (s == null) {
                    Toast.makeText(SurveyActivity.this, "No survey for this event yet", Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }
                ((TextView) findViewById(R.id.surveyTitleView)).setText(s.title);
                ((TextView) findViewById(R.id.q1View)).setText("1. " + s.question1);
                ((TextView) findViewById(R.id.q2View)).setText("2. " + s.question2);
                ((TextView) findViewById(R.id.q3View)).setText("3. " + s.question3);
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
            }
        });
    }

    // returns the number (1-5) picked in a RadioGroup, or 0 if nothing is picked
    private int getRating(int groupId) {
        RadioGroup group = findViewById(groupId);
        int checkedId = group.getCheckedRadioButtonId();
        if (checkedId == -1) return 0;
        RadioButton button = findViewById(checkedId);
        return Integer.parseInt(button.getText().toString());
    }

    public void submit(View view) {
        SurveyResponse r = new SurveyResponse();
        r.answer1 = getRating(R.id.q1Group);
        r.answer2 = getRating(R.id.q2Group);
        r.answer3 = getRating(R.id.q3Group);
        r.comment = ((EditText) findViewById(R.id.commentText)).getText().toString().trim();

        if (r.answer1 == 0 || r.answer2 == 0 || r.answer3 == 0) {
            Toast.makeText(this, "Please answer all 3 questions", Toast.LENGTH_SHORT).show();
            return;
        }

        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        db.child("surveyResponses").child(eventId).child(uid).setValue(r);

        Toast.makeText(this, "Thanks for your feedback!", Toast.LENGTH_SHORT).show();
        finish();
    }
}