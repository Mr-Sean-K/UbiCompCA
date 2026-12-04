package com.example.libertiesevents;

import com.google.firebase.database.IgnoreExtraProperties;


@IgnoreExtraProperties
public class Subscription {

    public String title;
    public long startTime;

    public Subscription()
    {

    }

    public Subscription(String title, long startTime)
    {
        this.title = title;
        this.startTime = startTime;
    }
}