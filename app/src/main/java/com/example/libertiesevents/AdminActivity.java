package com.example.libertiesevents;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import android.widget.AdapterView;


// admin home screen
public class AdminActivity extends AppCompatActivity {

    ArrayList<Event> events = new ArrayList<>();
    ArrayList<String> rows = new ArrayList<>();
    ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, rows);
        ListView list = findViewById(R.id.adminList);
        list.setAdapter(adapter);

        list.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View row, int index, long rowID) {
                Intent i = new Intent(AdminActivity.this, AdminSurveyActivity.class);
                i.putExtra("eventId", events.get(index).id);
                i.putExtra("eventTitle", events.get(index).title);
                startActivity(i);
            }
        });

        FirebaseDatabase.getInstance().getReference("events")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        events.clear();
                        rows.clear();
                        for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                            Event e = snapshot.getValue(Event.class);
                            events.add(e);
                            rows.add(e.listText());
                        }
                        adapter.notifyDataSetChanged(); // redraw the list
                    }

                    @Override
                    public void onCancelled(DatabaseError databaseError) {
                    }
                });
    }

    public void signOut(View view) {
        FirebaseAuth.getInstance().signOut();
        startActivity(new Intent(this, AuthActivity.class));
        finish();
    }
    // add event button
    public void addEvent(View view) {
        startActivity(new Intent(this, AddEventActivity.class));
    }
}