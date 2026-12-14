package com.example.sportsclubclient;

public class SetMemberNameMessage extends Message {
    private static final long serialVersionUID = 1L;
    private String memberName;

    public SetMemberNameMessage(String senderID,String memberName) {
        super(senderID);
        this.memberName = memberName;
    }

    public String getMemberName() {return memberName;}
}
