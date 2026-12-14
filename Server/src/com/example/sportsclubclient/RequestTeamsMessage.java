package com.example.sportsclubclient;

public class RequestTeamsMessage extends Message {
    private static final long serialVersionUID = 1L;

    public RequestTeamsMessage(String senderID){
        super(senderID);
    }
}
