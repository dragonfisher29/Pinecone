package com.pinecone.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.pinecone.entity.Appointment;
import com.pinecone.entity.User;
import com.pinecone.entity.Clinic;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    
    List<Appointment> findByUser(User user);
    
    List<Appointment> findByUserId(Long userId);
    
    List<Appointment> findByStatus(Appointment.AppointmentStatus status);
    
    List<Appointment> findByAppointmentDateBetween(LocalDateTime start, LocalDateTime end);

    boolean existsByClinicAndAppointmentDate(Clinic clinic, LocalDateTime appointmentDate);

    void deleteByUserId(Long userId);
}
