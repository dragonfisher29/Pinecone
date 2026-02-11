package com.pinecone.model;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Appointment {

    private Long id;

    private User user;

    private LocalDateTime appointmentDate;

    private String description;

    private AppointmentStatus status;

    private String clinicName;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    public enum AppointmentStatus {
        SCHEDULED,
        COMPLETED,
        CANCELLED,
        RESCHEDULED
    }
}
