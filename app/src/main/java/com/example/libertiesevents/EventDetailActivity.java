package com.example.libertiesevents;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;
import com.google.firebase.auth.FirebaseAuth;
import android.content.Intent;
import android.net.Uri;
import android.app.AlarmManager;
import android.app.PendingIntent;


public class EventDetailActivity extends AppCompatActivity {

    String eventId;
    String uid;
    boolean isSubscribed = false;
    Event event;
    DatabaseReference db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_detail);

        eventId = getIntent().getStringExtra("eventId");
        db = FirebaseDatabase.getInstance().getReference();

        db.child("events").child(eventId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                event = dataSnapshot.getValue(Event.class);

                ((TextView) findViewById(R.id.titleView)).setText(event.title);
                ((TextView) findViewById(R.id.detailsView)).setText(
                        Event.formatDate(event.startTime) + "\n"
                                + event.address + "\n"
                                + event.category + "  ·  " + event.price + "\n\n"
                                + event.description + "\n\n"
                                + "Organised by " + event.organiser + "\n" + event.contact);
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
            }
        });

        uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        // check once whether this user is already subscribed
        db.child("subscriptions").child(uid).child(eventId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                isSubscribed = dataSnapshot.exists();
                if (isSubscribed) {
                    ((Button) findViewById(R.id.subscribeButton)).setText("Unsubscribe");
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
            }
        });
    }

    // subscribe or unsubscribe button
    public void subscribe(View view) {
        Button button = (Button) view;

        if (!isSubscribed) {
            db.child("subscriptions").child(uid).child(eventId).setValue(new Subscription(event.title, event.startTime));
            Toast.makeText(this, "Subscribed", Toast.LENGTH_SHORT).show();
            button.setText("Unsubscribe");
            isSubscribed = true;

            // reminder 1 hour before the event start
            AlarmManager alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);
            alarmManager.set(AlarmManager.RTC_WAKEUP, event.startTime - 60 * 60 * 1000, reminderIntent());
        } else {
            db.child("subscriptions").child(uid).child(eventId).removeValue();
            Toast.makeText(this, "Unsubscribed", Toast.LENGTH_SHORT).show();
            button.setText("Subscribe");
            isSubscribed = false;

            // cancel the reminder
            AlarmManager alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);
            alarmManager.cancel(reminderIntent());
        }
    }

    // share event with friends (optional feature)
    // createChooser shows the share sheet (https://developer.android.com/training/sharing/send)
    public void shareClick(View view) {
        Intent sendIntent = new Intent();
        sendIntent.setAction(Intent.ACTION_SEND);
        sendIntent.putExtra(Intent.EXTRA_TEXT, "Join me at " + event.title + " - "
                + Event.formatDate(event.startTime) + " at " + event.address);
        sendIntent.setType("text/plain");
        startActivity(Intent.createChooser(sendIntent, "Share event via"));
    }

    // Directions (optional feature) opens Google Maps at the event
    // code source: https://developer.android.com/guide/components/intents-common#Maps
    public void directionsClick(View view) {
        Uri location = Uri.parse("geo:0,0?q=" + event.latitude + "," + event.longitude);
        startActivity(new Intent(Intent.ACTION_VIEW, location));
    }

    // alarm that triggers ReminderReceiver, eventId.hashCode() gives each event its own alarm.
    private PendingIntent reminderIntent() {
        Intent intent = new Intent(this, ReminderReceiver.class);
        intent.putExtra("title", event.title);
        return PendingIntent.getBroadcast(this, 234324243, intent, PendingIntent.FLAG_IMMUTABLE);
    }

    // give feedback button
    public void survey(View view) {
        Intent i = new Intent(this, SurveyActivity.class);
        i.putExtra("eventId", eventId);
        startActivity(i);
    }
}