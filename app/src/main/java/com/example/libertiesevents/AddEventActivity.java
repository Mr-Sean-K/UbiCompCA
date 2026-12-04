package com.example.libertiesevents;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import android.location.Address;
import android.location.Geocoder;
import java.io.IOException;
import java.util.List;

public class AddEventActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_event);
    }

    // helper to keep code simple
    private String text(int id) {
        return ((EditText) findViewById(id)).getText().toString().trim();
    }

    // save button
    public void saveEvent(View view) {
        String title = text(R.id.titleText);
        String date = text(R.id.dateText);
        String time = text(R.id.timeText);
        String lat = text(R.id.latText);
        String lng = text(R.id.lngText);

        // same as validateForm() in FirebaseAuthNews
        if (TextUtils.isEmpty(title) || TextUtils.isEmpty(date) || TextUtils.isEmpty(time) || TextUtils.isEmpty(lat) || TextUtils.isEmpty(lng)) {
            Toast.makeText(this, "Title, date, time and location are required", Toast.LENGTH_LONG).show();
            return;
        }

        long startTime;
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            Date d = sdf.parse(date + " " + time);
            startTime = d.getTime();
        } catch (ParseException ex) {
            Toast.makeText(this, "Date must be dd/MM/yyyy and time HH:mm", Toast.LENGTH_LONG).show();
            return;
        }

        // build the event
        Event e = new Event();
        e.title = title;
        e.description = text(R.id.descText);
        e.type = ((RadioButton) findViewById(R.id.radioService)).isChecked() ? "service" : "event";
        e.category = ((Spinner) findViewById(R.id.categorySpinner)).getSelectedItem().toString();
        e.organiser = text(R.id.organiserText);
        e.contact = text(R.id.contactText);
        e.startTime = startTime;
        e.address = text(R.id.addressText);
        e.latitude = Double.parseDouble(lat);
        e.longitude = Double.parseDouble(lng);
        e.price = TextUtils.isEmpty(text(R.id.priceText)) ? "Free" : text(R.id.priceText);
        e.createdBy = FirebaseAuth.getInstance().getCurrentUser().getUid();

        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("events").push();
        e.id = ref.getKey();
        ref.setValue(e);

        Toast.makeText(this, "Saved: " + title, Toast.LENGTH_SHORT).show();
        finish();   // back to the admin dashboard


    }

    // find location button
    // code source: https://developer.android.com/reference/android/location/Geocoder
    public void findAddress(View view) {
        String address = text(R.id.addressText);
        if (TextUtils.isEmpty(address)) {
            Toast.makeText(this, "Type an address first", Toast.LENGTH_SHORT).show();
            return;
        }
        Geocoder geocoder = new Geocoder(this, Locale.getDefault());
        try {
            List<Address> results = geocoder.getFromLocationName(address + ", Dublin, Ireland", 1);
            if (results != null && !results.isEmpty()) {
                ((EditText) findViewById(R.id.latText)).setText(String.valueOf(results.get(0).getLatitude()));
                ((EditText) findViewById(R.id.lngText)).setText(String.valueOf(results.get(0).getLongitude()));
                Toast.makeText(this, "Location found", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Address not found - enter latitude/longitude by hand", Toast.LENGTH_LONG).show();
            }
        } catch (IOException ex) {
            Toast.makeText(this, "Lookup failed: " + ex.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}