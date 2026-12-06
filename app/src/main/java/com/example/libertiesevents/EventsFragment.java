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
import android.content.Context;
import android.location.Location;
import android.location.LocationManager;
import android.widget.CheckBox;
import android.widget.Toast;

public class EventsFragment extends Fragment {

    ArrayList<Event> allEvents = new ArrayList<>(); // all events from Firebase
    ArrayList<Event> shownEvents = new ArrayList<>(); // what's in the active list right now
    ArrayList<String> rows = new ArrayList<>();
    ArrayAdapter<String> adapter;
    Spinner categorySpinner;
    CheckBox nearMeCheck;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_events, container, false);

        categorySpinner = view.findViewById(R.id.categorySpinner);
        nearMeCheck = view.findViewById(R.id.nearMeCheck);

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

        // get the phone's last known location
        Location me = null;
        if (nearMeCheck.isChecked()) {
            LocationManager lm = (LocationManager) getActivity().getSystemService(Context.LOCATION_SERVICE);
            try {
                me = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER);
            } catch (SecurityException ex) {
                // permission not given
            }
            if (me == null) {
                Toast.makeText(getActivity(), "Location not available", Toast.LENGTH_SHORT).show();
                nearMeCheck.setChecked(false);
            }
        }

        shownEvents.clear();
        rows.clear();
        for (Event e : allEvents) {
            if (!category.equals("All") && !category.equals(e.category)) continue;

            if (me != null) {
                // EXTERNAL: distance in metres between me and the event
                float[] distance = new float[1];
                Location.distanceBetween(me.getLatitude(), me.getLongitude(), e.latitude, e.longitude, distance);
                if (distance[0] > 1000) continue;
            }

            shownEvents.add(e);
            rows.add(e.listText());
        }
        adapter.notifyDataSetChanged();
    }
}