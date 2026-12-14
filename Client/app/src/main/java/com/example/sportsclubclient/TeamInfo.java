package com.example.sportsclubclient;

import java.io.Serializable;

public class TeamInfo implements Serializable {
    private static final long serialVersionUID = 1L;
    private String teamName, day, time, location;

    public TeamInfo(String teamName, String day, String time, String location) {
        this.teamName = teamName;
        this.day = day;
        this.time = time;
        this.location = location;
    }

    @Override
    public String toString() {
        return "Name: " + teamName + ", Day: " + day + ", Time: " + time + ", Location: " + location;
    }

    public String getDay() {
        return day;
    }

    public String getLocation() {
        return location;
    }

    public String getTeamName() {
        return teamName;
    }

    public String getTime() {
        return time;
    }
}
