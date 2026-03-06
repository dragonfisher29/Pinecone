package com.pinecone.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank
    @Column(nullable = false, length = 100)
    private String firstName;
    
    @NotBlank
    @Column(nullable = false, length = 100)
    private String lastName;
    
    @Email
    @NotBlank
    @Column(nullable = false, unique = true, length = 255)
    private String email;
    
    @NotBlank
    @Column(nullable = false)
    private String password;
    
    @Column(length = 20)
    private String phoneNumber;

    @Column
    private Integer age;

    @Column(length = 20)
    private String sex;

    @Column(length = 50)
    private String sexualOrientation;
    
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;
    
    @Builder.Default
    @Column(nullable = false)
    private boolean active = true;
}
