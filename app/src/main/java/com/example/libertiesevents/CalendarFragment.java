package com.example.libertiesevents;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CalendarView;
import android.widget.ListView;
import androidx.fragment.app.Fragment;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.Calendar;

public class CalendarFragment extends Fragment {

    ArrayList<Event> allEvents = new ArrayList<>();
    ArrayList<Event> dayEvents = new ArrayList<>();
    ArrayList<String> rows = new ArrayList<>();
    ArrayAdapter<String> adapter;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_calendar, container, false);

        adapter = new ArrayAdapter<>(getActivity(), android.R.layout.simple_list_item_1, rows);
        ListView list = view.findViewById(R.id.dayList);
        list.setAdapter(adapter);

        list.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View row, int index, long rowID) {
                Intent i = new Intent(getActivity(), EventDetailActivity.class);
                i.putExtra("eventId", dayEvents.get(index).id);
                startActivity(i);
            }
        });

        // when the user taps a day, show that day's events
        CalendarView calendarView = view.findViewById(R.id.calendarView);
        calendarView.setOnDateChangeListener(new CalendarView.OnDateChangeListener() {
            @Override
            public void onSelectedDayChange(CalendarView cv, int year, int month, int day) {
                showDay(year, month, day);
            }
        });

        // load events once, then show today's
        FirebaseDatabase.getInstance().getReference("events").orderByChild("startTime")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                            allEvents.add(snapshot.getValue(Event.class));
                        }
                        Calendar today = Calendar.getInstance();
                        showDay(today.get(Calendar.YEAR), today.get(Calendar.MONTH), today.get(Calendar.DAY_OF_MONTH));
                    }

                    @Override
                    public void onCancelled(DatabaseError databaseError) {
                    }
                });

        return view;
    }

    // shows events that start between midnight and the end of the chosen day
    private void showDay(int year, int month, int day) {
        Calendar c = Calendar.getInstance();
        c.set(year, month, day, 0, 0, 0);
        long dayStart = c.getTimeInMillis();
        long dayEnd = dayStart + 24 * 60 * 60 * 1000;

        dayEvents.clear();
        rows.clear();
        for (Event e : allEvents) {
            if (e.startTime >= dayStart && e.startTime < dayEnd) {
                dayEvents.add(e);
                rows.add(e.listText());
            }
        }
        adapter.notifyDataSetChanged();
    }
}