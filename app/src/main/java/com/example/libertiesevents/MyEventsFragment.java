package com.example.libertiesevents;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import androidx.fragment.app.Fragment;
import com.google.firebase.auth.FirebaseAuth;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;

public class MyEventsFragment extends Fragment {

    ArrayList<String> eventIds = new ArrayList<>();
    ArrayList<String> rows = new ArrayList<>();
    ArrayAdapter<String> adapter;
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_my_events, container, false);

        adapter = new ArrayAdapter<>(getActivity(), android.R.layout.simple_list_item_1, rows);
        ListView list = view.findViewById(R.id.myList);
        list.setAdapter(adapter);

        list.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View row, int index, long rowID) {
                Intent i = new Intent(getActivity(), EventDetailActivity.class);
                i.putExtra("eventId", eventIds.get(index));
                startActivity(i);
            }
        });

        Button signOut = view.findViewById(R.id.signOutButton);
        signOut.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FirebaseAuth.getInstance().signOut();
                startActivity(new Intent(getActivity(), AuthActivity.class));
                getActivity().finish();
            }
        });

        return view;
    }

    // runs every time this tab is shown to keep the list always up to date
    @Override
    public void onResume() {
        super.onResume();
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        FirebaseDatabase.getInstance().getReference("subscriptions").child(uid)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        eventIds.clear();
                        rows.clear();
                        for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                            Subscription s = snapshot.getValue(Subscription.class);
                            eventIds.add(snapshot.getKey());   // the key is the eventId
                            rows.add(s.title + "\n" + Event.formatDate(s.startTime));
                        }
                        adapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(DatabaseError databaseError) {
                    }
                });
    }
}