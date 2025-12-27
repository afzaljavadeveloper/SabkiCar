package com.example.SabkiCar.auth.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendOtpEmail(String toEmail, String otp) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Sabki Car - Email Verification OTP");
        message.setText(
                "Your OTP is: " + otp +
                        "\nValid for 5 minutes.\n\nSabki Car Team"
        );
        mailSender.send(message);
    }

    public void resetPasswordEmail(String toEmail, String otp) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Sabki Car - OTP for reset your Password");
        message.setText(
                "Your OTP for reset the password is : " + otp +
                        "\nValid for 5 minutes.\n\nSabki Car Team"
        );
        mailSender.send(message);
    }
}
