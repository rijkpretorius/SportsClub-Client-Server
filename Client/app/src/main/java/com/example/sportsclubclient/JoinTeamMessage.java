package com.example.sportsclubclient;

public class JoinTeamMessage extends Message {
    private static final long serialVersionUID = 1L;
    private String teamName;

    public JoinTeamMessage(String senderID,String teamName) {
        super(senderID);
        this.teamName = teamName;
    }

    public String getTeamName() {return teamName;}
}
