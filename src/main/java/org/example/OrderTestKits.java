package org.example;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

public class OrderTestKits {
    private int orderId;
    private String kitName;
    private LocalDateTime date;
    private String type; // e.g. "Home Kit"
    private String status; // e.g. "Processing", "Shipped", "Delivered"
    private String address;

    public OrderTestKits(int orderId, String kitName, LocalDateTime date, String type, String status, String address) {
        this.orderId = orderId;
        this.kitName = kitName;
        this.date = date;
        this.type = type;
        this.status = status;
        this.address = address;
    }

    public static List<String> getAvailableKits() {
        return Arrays.asList(
            "Chlamydia & Gonorrhea Home Kit",
            "HIV Home Test Kit",
            "Syphilis Home Test Kit",
            "Full Sexual Health Screen (4-in-1)"
        );
    }

    public static boolean validateOrder(String kit, String address) {
        return kit != null && address != null && !address.trim().isEmpty();
    }

    public static OrderTestKits createOrder(User user, String kitName, String address) {
        int bookingId = user.getBookingTestKits().size() + 1001;
        return new OrderTestKits(bookingId, kitName, LocalDateTime.now(), "Home Kit", "Processing", address);
    }

    public int getOrderId() {
        return orderId;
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
