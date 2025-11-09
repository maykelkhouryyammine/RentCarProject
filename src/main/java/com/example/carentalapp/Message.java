package com.example.carentalapp;
public class Message {
    private int id;
    private String email;
    private String message;
    private String date;
    private String red;


    public Message(int id, String email, String message, String date,String red) {
        this.id = id;
        this.email = email;
        this.message = message;
        this.date = date;
        this.red=red;
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getMessage() {
        return message;
    }

    public String getDate() {
        return date;
    }

    public String getRed() {
        return red;
    }

    // Setters
    public void setId(int id) {
        this.id = id;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public void setRed(String red) {
        this.red = red;
    }

    @Override
    public String toString() {
        return "Message{id=" + id + ", email='" + email + "', message='" + message + "', date='" + date + "'}";
    }
}