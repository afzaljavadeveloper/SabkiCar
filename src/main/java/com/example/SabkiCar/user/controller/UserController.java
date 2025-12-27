package com.example.SabkiCar.user.controller;

import com.example.SabkiCar.kafka.KafkaProducer;
import com.example.SabkiCar.auth.dto.Otp;
import com.example.SabkiCar.user.model.User;
import com.example.SabkiCar.user.repository.OtpRepository;
import com.example.SabkiCar.user.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.Random;

@Controller
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private KafkaProducer kafkaProducer;

    @Autowired
    private SmsService smsService;

    @Autowired
    private OtpRepository otpRepository;


    // -------------------- REGISTER PAGE --------------------
    @GetMapping("/register")
    public String showRegisterPage() {
        return "IndiancarHome/register";
    }


    // -------------------- REGISTER USER --------------------
    @PostMapping("/register")
    public String registerUser(User user,
                               RedirectAttributes redirectAttributes,
                               HttpSession session) {

        String fullPhone = user.getCountryCode() + user.getPhone();
        user.setPhone(fullPhone);

        // Check duplicates
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            redirectAttributes.addFlashAttribute("message", "Email already exists!");
            return "redirect:/login";
        }

        if (userRepository.findByPhone(fullPhone).isPresent()) {
            redirectAttributes.addFlashAttribute("message", "Phone already exists!");
            return "redirect:/login";
        }

        // ❗ DO NOT SAVE USER YET (Approach 1)
        user.setVerified(false);
        session.setAttribute("tempUser", user);

        // Generate OTP
        String otp = generateOtp();
        smsService.sendOtp(fullPhone, otp);

        // Save OTP to DB WITHOUT Login
        saveOtpOnlyWithPhone(fullPhone, otp);

        // Save phone in session for verification
        session.setAttribute("phone", fullPhone);

        redirectAttributes.addFlashAttribute("message", "OTP sent! Verify now.");
        return "redirect:/verify-otp";
    }


    // -------------------- SHOW VERIFY OTP PAGE --------------------
    @GetMapping("/verify-otp")
    public String showVerifyOtpPage() {
        return "IndiancarHome/verify-otp";
    }


    // -------------------- VERIFY OTP --------------------
    @PostMapping("/verify-otp")
    public String verifyOtp(String otp,
                            HttpSession session,
                            RedirectAttributes redirectAttributes) {

        String phone = (String) session.getAttribute("phone");

        if (phone == null) {
            redirectAttributes.addFlashAttribute("message", "Session expired. Please register again.");
            return "redirect:/register";
        }

        // Fetch latest unused OTP for phone
        Otp otpRecord = otpRepository.findTopByPhoneAndConsumedFalseOrderByCreatedAtDesc(phone)
                .orElse(null);

        if (otpRecord == null) {
            redirectAttributes.addFlashAttribute("message", "OTP not found! Request a new one.");
            return "redirect:/verify-otp";
        }

        if (otpRecord.getExpiresAt().isBefore(LocalDateTime.now())) {
            redirectAttributes.addFlashAttribute("message", "OTP expired! Request a new one.");
            return "redirect:/verify-otp";
        }

        if (!otpRecord.getOtpCode().equals(otp)) {
            redirectAttributes.addFlashAttribute("message", "Invalid OTP! Try again.");
            return "redirect:/verify-otp";
        }

        // Mark OTP as consumed
        otpRecord.setConsumed(true);
        otpRepository.save(otpRecord);

        // Retrieve temp Login from session
        User tempUser = (User) session.getAttribute("tempUser");

        if (tempUser == null) {
            redirectAttributes.addFlashAttribute("message", "Session expired. Register again.");
            return "redirect:/register";
        }

        // Now save verified Login
        tempUser.setVerified(true);
        User finalSavedUser = userRepository.save(tempUser);

        // Send to Kafka
        try {
            kafkaProducer.sendUser(finalSavedUser);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("message", "Verified, but Kafka error: " + e.getMessage());
        }

        // Clear session
        session.removeAttribute("tempUser");
        session.removeAttribute("phone");

        redirectAttributes.addFlashAttribute("message", "Verification successful! Please login.");
        return "redirect:/login";
    }


    // -------------------- RESEND OTP --------------------
    @GetMapping("/resend-otp")
    public String resendOtp(HttpSession session,
                            RedirectAttributes redirectAttributes) {

        String phone = (String) session.getAttribute("phone");

        if (phone == null) {
            redirectAttributes.addFlashAttribute("message", "Session expired. Register again.");
            return "redirect:/register";
        }

        String newOtp = generateOtp();
        smsService.sendOtp(phone, newOtp);

        saveOtpOnlyWithPhone(phone, newOtp);

        redirectAttributes.addFlashAttribute("message", "New OTP sent!");
        return "redirect:/verify-otp";
    }


    // -------------------- HELPER METHODS --------------------
    private String generateOtp() {
        return String.valueOf(new Random().nextInt(900000) + 100000);
    }

    // SAVE OTP WITHOUT USER
    private void saveOtpOnlyWithPhone(String phone, String otp) {
        Otp otpEntity = new Otp();
        otpEntity.setPhone(phone);
        otpEntity.setOtpCode(otp);
        otpEntity.setExpiresAt(LocalDateTime.now().plusMinutes(5));
        otpRepository.save(otpEntity);
    }
}
