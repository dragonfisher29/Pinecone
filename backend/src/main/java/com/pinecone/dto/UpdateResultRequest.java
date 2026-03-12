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
public class UpdateResultRequest {

    private LocalDateTime resultDate;

    private String notes;
    private String result;

    private String imageBase64;
    private String imageContentType;
    private String imageFileName;
}

