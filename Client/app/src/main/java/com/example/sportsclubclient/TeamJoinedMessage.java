package com.example.sportsclubclient;

public class TeamJoinedMessage extends Message {
    private static final long serialVersionUID = 1L;
    String teamName;
    String memberName;
    public TeamJoinedMessage(String senderID, String teamName, String memberName) {
        super(senderID);
        this.teamName = teamName;
        this.memberName = memberName;
    }

    public String getTeamName() {return teamName;}
    public String getMemberName() {return memberName;}
}
