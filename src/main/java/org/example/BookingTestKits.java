package org.example;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class BookingTestKits {
    private int bookingId;
    private String kitName;
    private LocalDateTime date;
    private String type; // e.g. "Home Kit"
    private String status; // e.g. "Processing", "Shipped", "Delivered"
    private String address;

    public BookingTestKits(int bookingId, String kitName, LocalDateTime date, String type, String status, String address) {
        this.bookingId = bookingId;
        this.kitName = kitName;
        this.date = date;
        this.type = type;
        this.status = status;
        this.address = address;
    }

    public int getBookingId() {
        return bookingId;
    }

    public String getKitName() {
        return kitName;
    }

    // Returns formatted string for UI
    public String getDateString() {
        return date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }
    
    public LocalDateTime getLocalDateTime() {
        return date;
    }

    public String getType() {
        return type;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getAddress() {
        return address;
    }
}
