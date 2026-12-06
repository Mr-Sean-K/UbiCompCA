package com.example.libertiesevents;

import com.google.firebase.database.IgnoreExtraProperties;

// users answers, saved at surveyResponses/eventId/uid.
@IgnoreExtraProperties
public class SurveyResponse {

    public int answer1;    // 1 to 5
    public int answer2;
    public int answer3;
    public String comment;

    public SurveyResponse()
    {

    }
}