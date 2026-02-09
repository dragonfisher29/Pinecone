package org.example;// Sam Lockie

import java.time.LocalDateTime;

public class Appointment {
    private LocalDateTime dateTime;
    private String title;
    private String location;
    private int id;
    private String type;

    public Appointment() {}

    public Appointment(int id, String title, String type, String location, LocalDateTime dateTime) {
        this.id = id;
        this.title = title;
        this.type = type;
        this.location = location;
        this.dateTime = dateTime;
    }

    public int getId() { return this.id; }
    public void setId(int id) { this.id = id; }

    public LocalDateTime getDateTime() { return this.dateTime; }
    public void setDateTime(LocalDateTime dateTime) { this.dateTime = dateTime; }

    public String getLocation() { return this.location; }
    public void setLocation(String location) { this.location = location; }

    public String getType() { return this.type; }
    public void setType(String type) { this.type = type; }

    public String getTitle() { return this.title; }
    public void setTitle(String title) { this.title = title; }
}
