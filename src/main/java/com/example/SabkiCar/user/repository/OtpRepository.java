package com.example.SabkiCar.user.repository;

import com.example.SabkiCar.auth.dto.Otp;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OtpRepository extends JpaRepository<Otp, Long> {

    Optional<Otp> findTopByPhoneAndConsumedFalseOrderByCreatedAtDesc(String phone);
}
