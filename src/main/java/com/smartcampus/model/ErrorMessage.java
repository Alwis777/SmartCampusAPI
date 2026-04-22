package com.smartcampus.model;

public class ErrorMessage {

    private int statusCode;
    private String message;
    private String documentation;

    public ErrorMessage() {}

    public ErrorMessage(int statusCode, String message, String documentation) {
        this.statusCode = statusCode;
        this.message = message;
        this.documentation = documentation;
    }

    public int getStatusCode() { return statusCode; }
    public void setStatusCode(int statusCode) { this.statusCode = statusCode; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getDocumentation() { return documentation; }
    public void setDocumentation(String documentation) { this.documentation = documentation; }
}