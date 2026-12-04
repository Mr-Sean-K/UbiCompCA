package com.example.libertiesevents;

import com.google.firebase.database.IgnoreExtraProperties;

// model class for one user
@IgnoreExtraProperties
public class User {

    public String name;
    public String email;
    public String role;   // user or admin

    public User()
    {

    }

    public User(String name, String email, String role)
    {
        this.name = name;
        this.email = email;
        this.role = role;
    }
}