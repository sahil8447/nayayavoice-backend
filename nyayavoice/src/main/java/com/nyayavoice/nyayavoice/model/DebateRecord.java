package com.nyayavoice.nyayavoice.model;

public class DebateRecord {

    private String userId;
    private String side;
    private String opponentArgument;
    private String aiResponse;
    private long timestamp;
    private double[] embedding;
    private double score;

    public DebateRecord() {
    }

    public DebateRecord(String side, String opponentArgument, String aiResponse, long timestamp) {
        this.side = side;
        this.opponentArgument = opponentArgument;
        this.aiResponse = aiResponse;
        this.timestamp = timestamp;
    }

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

    public String getAiResponse() {
        return aiResponse;
    }

    public void setAiResponse(String aiResponse) {
        this.aiResponse = aiResponse;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public double[] getEmbedding() {
        return embedding;
    }

    public void setEmbedding(double[] embedding) {
        this.embedding = embedding;
    }

    public double getScore() {
        return score;
    }

    public void setScore(double score) {
        this.score = score;
    }
}