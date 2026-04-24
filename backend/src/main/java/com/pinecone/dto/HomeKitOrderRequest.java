package com.pinecone.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HomeKitOrderRequest {

    @NotNull
    private Long homeKitId;

    @NotBlank
    private String address;
}

