package com.example.libertiesevents;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.Fragment;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

// map tab: a pin for every upcoming event, tap a pin's label to open the event

public class MapTabFragment extends Fragment implements OnMapReadyCallback {

    GoogleMap map;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_map, container, false);

        SupportMapFragment mf = (SupportMapFragment) getChildFragmentManager().findFragmentById(R.id.map);
        mf.getMapAsync(this);   // calls onMapReady when the map has loaded

        return view;
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        map = googleMap;

        // centre on the Liberties
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(53.3418, -6.2790), 15));

        // tapping a pin's label opens that event
        map.setOnInfoWindowClickListener(new GoogleMap.OnInfoWindowClickListener() {
            @Override
            public void onInfoWindowClick(Marker marker) {
                Intent i = new Intent(getActivity(), EventDetailActivity.class);
                i.putExtra("eventId", (String) marker.getTag());
                startActivity(i);
            }
        });

        // read events once and add a pin for each
        FirebaseDatabase.getInstance().getReference("events")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                            Event e = snapshot.getValue(Event.class);
                            if (!e.stillOn()) continue;

                            Marker marker = map.addMarker(new MarkerOptions()
                                    .position(new LatLng(e.latitude, e.longitude))
                                    .title(e.title)
                                    .snippet(Event.formatDate(e.startTime)));
                            marker.setTag(e.id);   // remember which event this pin is
                        }
                    }

                    @Override
                    public void onCancelled(DatabaseError databaseError) {
                    }
                });
    }
}