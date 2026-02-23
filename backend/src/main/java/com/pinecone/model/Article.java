package com.pinecone.model;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Article {
    
    private Long id;
    
    @NotBlank(message = "Title is required")
    private String title;
    
    @NotBlank(message = "Read type is required")
    private String readType;
    
    private String shortDescription;
    
    private String fullContent;
    
    private String author;

    private Integer minAge;

    private Integer maxAge;

    private String sex;

    private String sexualOrientation;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    private Boolean published;
    
    private LocalDateTime publishedAt;
    
    private Integer viewCount;
}
