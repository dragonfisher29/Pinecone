package org.example.client;

import org.example.auth.TokenManager;

import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AppointmentClient extends BaseHttpClient {

    private final TokenManager tokenManager;

    public AppointmentClient() {
        super();
        this.tokenManager = TokenManager.getInstance();
    }

    public BackendAppointment createAppointment(Long userId, LocalDateTime appointmentDate, String reason, String notes) throws Exception {
        if (userId == null) {
            throw new IllegalArgumentException("userId is required");
        }
        BackendAppointment request = new BackendAppointment();
        request.setAppointmentDate(appointmentDate);
        request.setReason(reason);
        request.setNotes(notes);

        String jsonBody = objectMapper.writeValueAsString(request);

        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/appointments/user/" + userId))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());

        int status = response.statusCode();
        if (status >= 200 && status < 300) {
            if (response.body() == null || response.body().isEmpty()) {
                return null;
            }
            return objectMapper.readValue(response.body(), BackendAppointment.class);
        } else if (status == 400) {
            String reasonHeader = response.headers()
                    .firstValue("X-Error-Reason")
                    .orElse(null);
            if (reasonHeader != null && !reasonHeader.isBlank()) {
                throw new IllegalArgumentException(reasonHeader);
            } else {
                throw new IllegalArgumentException("Appointment time is not available.");
            }
        } else {
            throw new RuntimeException("HTTP request failed with status: " + status + ", body: " + response.body());
        }
    }

    public List<org.example.Appointment> getUserAppointments(Long userId) throws Exception {
        if (userId == null) {
            return new ArrayList<>();
        }

        List<BackendAppointment> backendAppointments =
                getList("/api/appointments/user/" + userId, BackendAppointment.class);

        List<org.example.Appointment> result = new ArrayList<>();
        for (BackendAppointment backend : backendAppointments) {
            LocalDateTime dateTime = backend.getAppointmentDate();
            String reason = backend.getReason() != null ? backend.getReason() : "";

            String location = "";
            if (backend.getClinic() != null && backend.getClinic().getName() != null) {
                location = backend.getClinic().getName();
            } else if (backend.getNotes() != null) {
                location = backend.getNotes();
            }

            org.example.Appointment appt = new org.example.Appointment(
                    backend.getId() != null ? backend.getId().intValue() : 0,
                    reason,
                    "",
                    location,
                    dateTime
            );
            result.add(appt);
        }

        return result;
    }

    private static class BackendAppointment {
        private Long id;
        private LocalDateTime appointmentDate;
        private String reason;
        private String notes;
        private String status;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private ClinicView clinic;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public LocalDateTime getAppointmentDate() {
            return appointmentDate;
        }

        public void setAppointmentDate(LocalDateTime appointmentDate) {
            this.appointmentDate = appointmentDate;
        }

        public String getReason() {
            return reason;
        }

        public void setReason(String reason) {
            this.reason = reason;
        }

        public String getNotes() {
            return notes;
        }

        public void setNotes(String notes) {
            this.notes = notes;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public LocalDateTime getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
        }

        public LocalDateTime getUpdatedAt() {
            return updatedAt;
        }

        public void setUpdatedAt(LocalDateTime updatedAt) {
            this.updatedAt = updatedAt;
        }

        public ClinicView getClinic() {
            return clinic;
        }

        public void setClinic(ClinicView clinic) {
            this.clinic = clinic;
        }

        private static class ClinicView {
            private Long id;
            private String name;

            public Long getId() {
                return id;
            }

            public void setId(Long id) {
                this.id = id;
            }

            public String getName() {
                return name;
            }

            public void setName(String name) {
                this.name = name;
            }
        }
    }
}
