package com.example.libertiesevents;

import com.google.firebase.database.IgnoreExtraProperties;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

@IgnoreExtraProperties
public class Event {

    public String id; // stored so other screens can find the event
    public String title;
    public String description;
    public String type; // event or service
    public String category;
    public String organiser;
    public String contact; // email or phone
    public long startTime; // date + time in milliseconds
    public String address;
    public double latitude; // for the map and "near me"
    public double longitude;
    public String price;
    public String createdBy; // uid of the admin who added it

    public Event()
    {

    }

    // text shown in list rows: title, then date and category underneath
    public String listText()
    {
        return title + "\n" + formatDate(startTime) + "  ·  " + category;
    }

    public boolean stillOn() { return type.equals("service") || startTime > System.currentTimeMillis(); }

    public static String formatDate(long millis)
    {
        SimpleDateFormat sdf = new SimpleDateFormat("EEE dd MMM yyyy, HH:mm", Locale.getDefault());
        return sdf.format(new Date(millis));
    }
}