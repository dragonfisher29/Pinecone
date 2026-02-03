package org.example;

import java.time.LocalDateTime;

public class BookingTestKits {
    private int bookingId ;
    private String name ;
    private LocalDateTime date;
    private String type ;

    public BookingTestKits(int bookingId, String name, LocalDateTime date, String type) {
        this.bookingId = bookingId;
        this.name = name;
        this.date = date;
        this.type = type;
    }

    public String getName() {
        return name;
    }
    public String getDate(){
        return (date.toString());
    }
    
    public LocalDateTime getLocalDateTime() {
        return date;
    }

    public String getType() {
        return type;
    }
}
