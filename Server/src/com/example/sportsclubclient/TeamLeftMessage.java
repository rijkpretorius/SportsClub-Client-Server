package com.example.sportsclubclient;

public class TeamLeftMessage extends Message {
    private static final long serialVersionUID = 1L;
    private String teamName;
    private String memberName;

    public TeamLeftMessage(String senderID, String teamName, String memberName) {
        super(senderID);
        this.teamName = teamName;
        this.memberName = memberName;
    }

    public String getTeamName() {return teamName;}
    public String getMemberName() {return memberName;}
}
