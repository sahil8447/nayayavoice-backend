package com.nyayavoice.nyayavoice.model;

public class DebateResponse {
    private String argument;
    private String source;

    public DebateResponse() {
    }

    public DebateResponse(String argument, String source) {
        this.argument = argument;
        this.source = source;
    }

    public String getArgument() {
        return argument;
    }

    public void setArgument(String argument) {
        this.argument = argument;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }
}