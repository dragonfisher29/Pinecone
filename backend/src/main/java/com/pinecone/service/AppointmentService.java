package com.pinecone.service;

import com.pinecone.entity.Appointment;
import com.pinecone.entity.User;
import com.pinecone.entity.Clinic;
import com.pinecone.repository.AppointmentRepository;
import com.pinecone.repository.ClinicClosureRepository;
import com.pinecone.repository.ClinicRepository;
import com.pinecone.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;
    private final ClinicClosureRepository clinicClosureRepository;
    private final ClinicRepository clinicRepository;

    @Transactional(readOnly = true)
    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Appointment> getAppointmentById(Long id) {
        return appointmentRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Appointment> getAppointmentsByUserId(Long userId) {
        return appointmentRepository.findByUserId(userId);
    }

    @Transactional(readOnly = true)
    public List<Appointment> getAppointmentsByStatus(Appointment.AppointmentStatus status) {
        return appointmentRepository.findByStatus(status);
    }

    @Transactional
    public Appointment createAppointment(Long userId, Appointment appointment) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userId));

        LocalDateTime appointmentDate = appointment.getAppointmentDate();
        if (appointmentDate == null) {
            throw new IllegalArgumentException("Appointment date is required");
        }

        if (appointmentDate.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Appointment date must be in the future");
        }

        DayOfWeek dayOfWeek = appointmentDate.getDayOfWeek();
        if (dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY) {
            throw new IllegalArgumentException("Clinic is closed on weekends");
        }

        LocalTime time = appointmentDate.toLocalTime();
        LocalTime startTime = LocalTime.of(10, 0);
        LocalTime endTime = LocalTime.of(16, 0);
        if (time.isBefore(startTime) || !time.isBefore(endTime)) {
            throw new IllegalArgumentException("Appointment must be between 10:00 and 16:00");
        }

        boolean closed = clinicClosureRepository
                .existsByStartTimeLessThanEqualAndEndTimeGreaterThanEqual(appointmentDate, appointmentDate);
        if (closed) {
            var closures = clinicClosureRepository
                    .findByStartTimeLessThanEqualAndEndTimeGreaterThanEqual(appointmentDate, appointmentDate);
            String reason = closures.isEmpty() ? null : closures.get(0).getReason();
            if (reason == null || reason.isBlank()) {
                throw new IllegalArgumentException("Clinic is closed at the selected time");
            } else {
                throw new IllegalArgumentException("Clinic is closed: " + reason);
            }
        }

        String locationName = appointment.getNotes();
        Clinic clinic = null;
        if (locationName != null && !locationName.isBlank()) {
            clinic = clinicRepository.findByName(locationName)
                    .orElseGet(() -> clinicRepository.save(
                            Clinic.builder().name(locationName).build()
                    ));
            boolean taken = appointmentRepository.existsByClinicAndAppointmentDate(clinic, appointmentDate);
            if (taken) {
                throw new IllegalArgumentException("This time is already booked at " + locationName);
            }
        }

        if (appointment.getStatus() == null) {
            appointment.setStatus(Appointment.AppointmentStatus.SCHEDULED);
        }

        appointment.setUser(user);
        appointment.setClinic(clinic);
        return appointmentRepository.save(appointment);
    }

    @Transactional
    public Appointment updateAppointment(Long id, Appointment appointmentDetails) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found with id: " + id));
        
        appointment.setAppointmentDate(appointmentDetails.getAppointmentDate());
        appointment.setReason(appointmentDetails.getReason());
        appointment.setStatus(appointmentDetails.getStatus());
        appointment.setNotes(appointmentDetails.getNotes());
        
        return appointmentRepository.save(appointment);
    }

    @Transactional
    public Appointment updateAppointmentStatus(Long id, Appointment.AppointmentStatus status) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found with id: " + id));
        if (status == null) {
            throw new IllegalArgumentException("Status is required");
        }
        appointment.setStatus(status);
        return appointmentRepository.save(appointment);
    }

    @Transactional
    public void deleteAppointment(Long id) {
        if (!appointmentRepository.existsById(id)) {
            throw new IllegalArgumentException("Appointment not found with id: " + id);
        }
        appointmentRepository.deleteById(id);
    }
}
