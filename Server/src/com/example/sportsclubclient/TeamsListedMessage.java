package com.example.sportsclubclient;

import java.util.List;

public class TeamsListedMessage extends Message {
    private static final long serialVersionUID = 1L;
    private List<TeamInfo> teams;

    public TeamsListedMessage(String senderID, List<TeamInfo> teams) {
        super(senderID);
        this.teams = teams;
    }

    public List<TeamInfo> getTeams() {return teams;}
}
