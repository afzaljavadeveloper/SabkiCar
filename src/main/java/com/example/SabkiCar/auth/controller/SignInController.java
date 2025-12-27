package com.example.SabkiCar.auth.controller;

import com.example.SabkiCar.auth.dto.PasswordResetOtp;
import com.example.SabkiCar.auth.repository.OtpResetRepository;
import com.example.SabkiCar.auth.service.EmailService;
import com.example.SabkiCar.auth.service.OtpService;
import com.example.SabkiCar.user.model.User;
import com.example.SabkiCar.user.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

@Controller
public class SignInController {

    private final UserService userService;
    private final OtpService otpService;
    private final EmailService emailService;
    private final OtpResetRepository otpRepository;

    public SignInController(UserService userService,
                            OtpService otpService,
                            EmailService emailService,
                            OtpResetRepository otpRepository) {
        this.userService = userService;
        this.otpService = otpService;
        this.emailService = emailService;
        this.otpRepository = otpRepository;
    }

    /* ===== SIGNUP ===== */
    @GetMapping("/signup")
    public String signupPage() {
        return "Signin/signup";
    }

    @PostMapping("/signup")
    public String signup(@RequestParam String firstName,
                         @RequestParam String lastName,
                         @RequestParam String email,
                         @RequestParam String password,
                         @RequestParam String phone,
                         HttpSession session,
                         Model model) {

        email = email.toLowerCase().trim();

        if (userService.findByEmail(email).isPresent()) {
            model.addAttribute("error", "Email already registered");
            return "Signin/signup";
        }

        User tempUser = new User();
        tempUser.setFirstName(firstName);
        tempUser.setLastName(lastName);
        tempUser.setEmail(email);
        tempUser.setPassword(password);
        tempUser.setPhone(phone);

        session.setAttribute("TEMP_USER", tempUser);

        otpService.sendOtp(email);
        model.addAttribute("email", email);

        return "Signin/checkemail";
    }

    @PostMapping("/verify-email-otp")
    public String verifyEmailOtp(@RequestParam String email,
                                 @RequestParam String otp,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {

        if (!otpService.verifyOtp(email, otp)) {
            redirectAttributes.addFlashAttribute("error", "Invalid or expired OTP");
            redirectAttributes.addFlashAttribute("email", email);
            return "redirect:/signup";
        }

        User user = (User) session.getAttribute("TEMP_USER");
        if (user == null) {
            redirectAttributes.addFlashAttribute("error", "Session expired. Please signup again.");
            return "redirect:/signup";
        }

        user.setEmailVerified(true);
        user.setEnabled(true);
        userService.register(user);

        session.removeAttribute("TEMP_USER");

        redirectAttributes.addFlashAttribute(
                "success", "🎉 Your account has been created successfully. Please login."
        );

        return "redirect:/login";
    }


    /* ===== FORGOT PASSWORD ===== */
    @GetMapping("/forgot-password")
    public String forgotPasswordPage() {
        return "Signin/forgot-password";
    }

    @PostMapping("/forgot-password")
    public String forgotPassword(
            @RequestParam String username,
            Model model) {

        String input = username.trim().toLowerCase();
        System.out.println("FORGOT INPUT = [" + input + "]");

        Optional<User> userOpt = input.contains("@")
                ? userService.findByEmail(input)
                : userService.findByPhone(input);

        if (userOpt.isEmpty()) {
            model.addAttribute("error", "No account found");
            return "Signin/forgot-password";
        }

        User user = userOpt.get();

        otpRepository.deleteByUsername(input);

        String otpCode = String.valueOf(100000 + new Random().nextInt(900000));

        PasswordResetOtp otp = new PasswordResetOtp();
        otp.setUsername(input);
        otp.setOtp(otpCode);
        otp.setUser(user);
        otp.setExpiryTime(LocalDateTime.now().plusMinutes(5));
        otp.setAttempts(0);

        otpRepository.save(otp);

        emailService.resetPasswordEmail(user.getEmail(), otpCode);

        model.addAttribute("success", "OTP sent to your email");
        model.addAttribute("otpSent", true);
        model.addAttribute("username", input);

        return "Signin/forgot-password";
    }



    @PostMapping("/verify-reset-otp")
    public String verifyResetOtp(@RequestParam String username,
                                 @RequestParam String otp,
                                 HttpSession session,
                                 Model model) {

        Optional<PasswordResetOtp> otpOpt =
                otpRepository.findTopByUsernameOrderByExpiryTimeDesc(username);

        if (otpOpt.isEmpty() ||
                otpOpt.get().getExpiryTime().isBefore(LocalDateTime.now())) {
            model.addAttribute("error", "OTP expired");
            return "Signin/forgot-password";
        }

        PasswordResetOtp savedOtp = otpOpt.get();

        if (!savedOtp.getOtp().equals(otp)) {
            savedOtp.setAttempts(savedOtp.getAttempts() + 1);
            otpRepository.save(savedOtp);
            model.addAttribute("error", "Invalid OTP");
            model.addAttribute("otpSent", true);
            model.addAttribute("username", username);
            return "Signin/forgot-password";
        }

        otpRepository.delete(savedOtp);
        session.setAttribute("RESET_USERNAME", username);

        return "redirect:/reset-password";
    }

    @GetMapping("/reset-password")
    public String resetPasswordPage(HttpSession session, Model model) {

        String username = (String) session.getAttribute("RESET_USERNAME");
        if (username == null) {
            return "redirect:/forgot-password";
        }

        model.addAttribute("username", username);
        return "Signin/reset-password";
    }

    @PostMapping("/reset-password")
    public String resetPassword(@RequestParam String password,
                                @RequestParam String confirmPassword,
                                HttpSession session,
                                Model model) {

        String username = (String) session.getAttribute("RESET_USERNAME");

        if (!password.equals(confirmPassword)) {
            model.addAttribute("error", "Passwords do not match");
            return "Signin/reset-password";
        }

        Optional<User> userOpt = username.contains("@")
                ? userService.findByEmail(username)
                : userService.findByPhone(username);

        userOpt.ifPresent(user -> userService.updatePassword(user, password));

        session.removeAttribute("RESET_USERNAME");

        model.addAttribute("success", "Password updated successfully");
        return "Signin/login";
    }
}
