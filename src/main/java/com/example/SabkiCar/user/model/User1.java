package com.example.SabkiCar.user.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "Login")
public class User1 {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "profile_image")
    private String profileImage;

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

   // private String dob;
    //private String gender;

    @Column(nullable = false, unique = true)
    private String email;

    private String countryCode;

    @Column(nullable = false, unique = true)
    private String phone;

    @Column(nullable = false)
    private String password;

    private boolean verified = false;

    // NEW: audit timestamps
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    private boolean emailVerified;   // ✅
    private boolean enabled = false;
    private boolean phoneVerified;
}
