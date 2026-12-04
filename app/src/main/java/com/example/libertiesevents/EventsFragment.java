package com.example.libertiesevents;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import androidx.fragment.app.Fragment;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import android.widget.Button;
import android.widget.Spinner;
import android.content.Intent;
import android.widget.AdapterView;

public class EventsFragment extends Fragment {

    ArrayList<Event> allEvents = new ArrayList<>(); // all events from Firebase
    ArrayList<Event> shownEvents = new ArrayList<>(); // what's in the active list right now
    ArrayList<String> rows = new ArrayList<>();
    ArrayAdapter<String> adapter;
    Spinner categorySpinner;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_events, container, false);

        categorySpinner = view.findViewById(R.id.categorySpinner);

        Button filterButton = view.findViewById(R.id.filterButton);
        filterButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showEvents();
            }
        });

        adapter = new ArrayAdapter<>(getActivity(), android.R.layout.simple_list_item_1, rows);
        ListView list = view.findViewById(R.id.eventsList);
        list.setAdapter(adapter);

        list.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View row, int index, long rowID) {
                Intent i = new Intent(getActivity(), EventDetailActivity.class);
                i.putExtra("eventId", shownEvents.get(index).id);
                startActivity(i);
            }
        });

        // read all events and sort by start time
        FirebaseDatabase.getInstance().getReference("events").orderByChild("startTime")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                            Event e = snapshot.getValue(Event.class);
                            if (e.stillOn()) {
                                allEvents.add(e);
                            }
                        }
                        showEvents();
                    }

                    @Override
                    public void onCancelled(DatabaseError databaseError) {
                    }
                });

        return view;
    }

    // puts events into the list and skips ones not in the chosen category
    private void showEvents() {
        String category = categorySpinner.getSelectedItem().toString();

        shownEvents.clear();
        rows.clear();
        for (Event e : allEvents) {
            if (!category.equals("All") && !category.equals(e.category)) continue;
            shownEvents.add(e);
            rows.add(e.listText());
        }
        adapter.notifyDataSetChanged();
    }
}