package com.example.SabkiCar.user.model;

import jakarta.persistence.*;
        import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "profile_image")
    private String profileImage;
    private String firstName;
    private String lastName;

    private String dob;
    private String gender;
    private String countryCode;

    @Column(nullable = true)
    private String phone;


    @Column(nullable = false)
    private String password;
    private String email;


    // NEW: audit timestamps
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    private boolean emailVerified;   // ✅
    private boolean verified = false;
    private boolean phoneVerified;
    @Column(nullable = false)
    private boolean enabled = false;
}
