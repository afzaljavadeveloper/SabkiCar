package com.example.SabkiCar.auth.service;

import com.example.SabkiCar.auth.repository.EmailOtpRepository;
import com.example.SabkiCar.auth.dto.EmailOtp;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Random;

@Service
public class OtpService {

    @Autowired
    private EmailOtpRepository otpRepository;

    @Autowired
    private EmailService emailService;

    @Value("${otp.expiry.minutes:5}")
    private int expiryMinutes;

    public void sendOtp(String rawEmail) {
        String email = rawEmail.toLowerCase().trim();

        // generate OTP
        String otp = String.valueOf(100000 + new Random().nextInt(900000));

        // overwrite old OTP safely
        EmailOtp emailOtp = otpRepository.findByEmail(email)
                .orElse(new EmailOtp());

        emailOtp.setEmail(email);
        emailOtp.setOtp(otp);
        emailOtp.setExpiryTime(LocalDateTime.now().plusMinutes(expiryMinutes));

        otpRepository.save(emailOtp);
        emailService.sendOtpEmail(email, otp);
    }

    public boolean verifyOtp(String rawEmail, String rawOtp) {

        String email = rawEmail.split(",")[0].toLowerCase().trim();
        String otp = rawOtp.trim();

        EmailOtp emailOtp = otpRepository.findByEmail(email).orElse(null);

        if (emailOtp == null) {
            System.out.println("❌ No OTP found for email: " + email);
            return false;
        }

        if (emailOtp.getExpiryTime().isBefore(LocalDateTime.now())) {
            System.out.println("❌ OTP expired");
            otpRepository.delete(emailOtp);
            return false;
        }

        if (!emailOtp.getOtp().equals(otp)) {
            System.out.println("❌ OTP mismatch. DB=" + emailOtp.getOtp());
            return false;
        }

        System.out.println("✅ OTP VERIFIED SUCCESS");
        otpRepository.delete(emailOtp);
        return true;
    }


}
