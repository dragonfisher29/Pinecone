package com.pinecone.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class CreateResultRequest {

    private Long userId;
    private Long appointmentId;

    private LocalDateTime appointmentDate;
    private LocalDateTime resultDate;

    private String notes;
    private Long clinicId;
    private String reason;
    private String result;

    private String imageBase64;
    private String imageContentType;
    private String imageFileName;
}

