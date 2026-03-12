package com.pinecone.service;

import com.pinecone.dto.CreateResultRequest;
import com.pinecone.dto.UpdateResultRequest;
import com.pinecone.entity.Appointment;
import com.pinecone.entity.Clinic;
import com.pinecone.entity.Result;
import com.pinecone.entity.User;
import com.pinecone.repository.AppointmentRepository;
import com.pinecone.repository.ClinicRepository;
import com.pinecone.repository.ResultRepository;
import com.pinecone.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ResultService {

    private final ResultRepository resultRepository;
    private final UserRepository userRepository;
    private final AppointmentRepository appointmentRepository;
    private final ClinicRepository clinicRepository;

    @Transactional
    public Result createResult(CreateResultRequest request) {
        if (request.getUserId() == null) {
            throw new IllegalArgumentException("userId is required");
        }
        if (request.getAppointmentId() == null && request.getAppointmentDate() == null) {
            throw new IllegalArgumentException("appointmentId or appointmentDate is required");
        }

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + request.getUserId()));

        Appointment appointment = null;
        if (request.getAppointmentId() != null) {
            appointment = appointmentRepository.findById(request.getAppointmentId())
                    .orElseThrow(() -> new IllegalArgumentException("Appointment not found with id: " + request.getAppointmentId()));
            if (appointment.getUser() == null || appointment.getUser().getId() == null || !appointment.getUser().getId().equals(user.getId())) {
                throw new IllegalArgumentException("Appointment does not belong to user");
            }
        }

        LocalDateTime appointmentDate = appointment != null ? appointment.getAppointmentDate() : request.getAppointmentDate();
        if (appointmentDate == null) {
            throw new IllegalArgumentException("appointmentDate is required");
        }

        Clinic clinic = null;
        if (appointment != null && appointment.getClinic() != null) {
            clinic = appointment.getClinic();
        } else if (request.getClinicId() != null) {
            clinic = clinicRepository.findById(request.getClinicId())
                    .orElseThrow(() -> new IllegalArgumentException("Clinic not found with id: " + request.getClinicId()));
        }

        String reason = appointment != null ? appointment.getReason() : request.getReason();
        LocalDateTime resultDate = request.getResultDate() != null ? request.getResultDate() : LocalDateTime.now();

        Result result = Result.builder()
                .user(user)
                .appointmentDate(appointmentDate)
                .resultDate(resultDate)
                .notes(request.getNotes())
                .clinic(clinic)
                .reason(reason)
                .result(request.getResult())
                .build();

        if (request.getImageBase64() != null && !request.getImageBase64().isBlank()) {
            byte[] decoded = decodeBase64(request.getImageBase64());
            result.setImages(decoded);
            result.setImagesContentType(request.getImageContentType());
            result.setImagesFileName(request.getImageFileName());
        }

        Result saved = resultRepository.save(result);

        if (appointment != null) {
            appointment.setStatus(Appointment.AppointmentStatus.COMPLETED);
            appointmentRepository.save(appointment);
        }

        return saved;
    }

    @Transactional(readOnly = true)
    public Optional<Result> getResultById(Long id) {
        return resultRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Result> getResultsForUser(Long userId) {
        return resultRepository.findByUserId(userId);
    }

    @Transactional
    public Result updateResult(Long id, UpdateResultRequest request) {
        if (id == null) {
            throw new IllegalArgumentException("id is required");
        }
        Result existing = resultRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Result not found with id: " + id));

        if (request.getResult() != null && request.getResult().isBlank()) {
            throw new IllegalArgumentException("result cannot be blank");
        }

        if (request.getResultDate() != null) {
            existing.setResultDate(request.getResultDate());
        }
        if (request.getNotes() != null) {
            existing.setNotes(request.getNotes());
        }
        if (request.getResult() != null) {
            existing.setResult(request.getResult());
        }

        if (request.getImageBase64() != null && !request.getImageBase64().isBlank()) {
            byte[] decoded = decodeBase64(request.getImageBase64());
            existing.setImages(decoded);
            existing.setImagesContentType(request.getImageContentType());
            existing.setImagesFileName(request.getImageFileName());
        }

        return resultRepository.save(existing);
    }

    private byte[] decodeBase64(String base64) {
        String trimmed = base64.trim();
        int comma = trimmed.indexOf(',');
        if (comma != -1 && trimmed.substring(0, comma).contains("base64")) {
            trimmed = trimmed.substring(comma + 1);
        }
        return Base64.getDecoder().decode(trimmed);
    }
}
