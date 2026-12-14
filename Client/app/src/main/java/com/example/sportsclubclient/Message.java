package com.example.sportsclubclient;

import java.io.Serializable;

public class Message implements Serializable {
    private static final long serialVersionUID = 1L;
    private String senderId;

    public Message(String senderId) {
        this.senderId = senderId;
    }
    public String getSenderId() {return senderId;}
}
