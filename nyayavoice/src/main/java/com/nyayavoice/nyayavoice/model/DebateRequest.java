package com.nyayavoice.nyayavoice.model;

public class DebateRequest {
    private String userId;
    private String side;
    private String opponentArgument;

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getSide() {
        return side;
    }

    public void setSide(String side) {
        this.side = side;
    }

    public String getOpponentArgument() {
        return opponentArgument;
    }

    public void setOpponentArgument(String opponentArgument) {
        this.opponentArgument = opponentArgument;
    }
}