package com.example.SabkiCar.auth.repository;


import com.example.SabkiCar.auth.dto.PasswordResetOtp;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OtpResetRepository
        extends JpaRepository<PasswordResetOtp, Long> {

    Optional<PasswordResetOtp> findTopByUsernameOrderByExpiryTimeDesc(String username);
    @Transactional
    void deleteByUsername(String username);
}
