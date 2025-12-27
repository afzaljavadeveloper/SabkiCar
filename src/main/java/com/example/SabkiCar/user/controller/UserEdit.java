package com.example.SabkiCar.user.controller;


import com.example.SabkiCar.user.model.User;
import com.example.SabkiCar.user.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class UserEdit {

    private final UserRepository userRepository;
    private final SmsService smsService;
    // 🔹 VIEW PROFILE
    @GetMapping("/your-info")
    public String yourInfoPage(Model model, HttpSession session) {

        User user = (User) session.getAttribute("loggedUser");

        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("user", user);

        return "Login/yourInformation";
    }


    // 🔹 UPDATE PROFILE
    @PostMapping("/update-profile")
    public String updateProfile(
            @ModelAttribute User user,
            @RequestParam(required = false) MultipartFile photo,
            HttpSession session,
            RedirectAttributes ra
    ) throws Exception {

        User loggedUser = (User) session.getAttribute("loggedUser");

        if (loggedUser == null) return "redirect:/login";

        // ✅ Update allowed fields
        loggedUser.setFirstName(user.getFirstName());
        loggedUser.setLastName(user.getLastName());
       loggedUser.setDob(user.getDob());
      loggedUser.setGender(user.getGender());

        userRepository.save(loggedUser);
        session.setAttribute("loggedUser", loggedUser);

        ra.addFlashAttribute("success", "Profile updated successfully");

        return "redirect:/your-info";
    }


    // ✅ IMAGE UPLOAD
    @PostMapping("/upload-profile-photo")
    @ResponseBody
    public ResponseEntity<String> uploadProfilePhoto(
            @RequestParam(value = "photo", required = false) MultipartFile photo,
            HttpSession session) throws Exception {

        if (photo == null || photo.isEmpty()) {
            return ResponseEntity.badRequest().body("NO_FILE");
        }

        User user = (User) session.getAttribute("loggedUser");
        if (user == null) {
            return ResponseEntity.status(401).body("UNAUTHORIZED");
        }

        // FOLDER
        String uploadDir = "uploads/profile/";
        File dir = new File(uploadDir);
        if (!dir.exists()) dir.mkdirs();

        // FILE NAME
        String fileName = UUID.randomUUID() + "_" + photo.getOriginalFilename();
        Path path = Paths.get(uploadDir + fileName);

        Files.write(path, photo.getBytes());

        // SAVE PATH IN DB
        user.setProfileImage("/uploads/profile/" + fileName);
        userRepository.save(user);

        // UPDATE SESSION
        session.setAttribute("loggedUser", user);

        return ResponseEntity.ok(user.getProfileImage());
    }



    @GetMapping("/request-otp")
    public String requestOtp(@RequestParam String type, HttpSession session) {

        User user = (User) session.getAttribute("loggedUser");

        String otp = String.valueOf((int)(Math.random() * 900000) + 100000);

        session.setAttribute("otp", otp);
        session.setAttribute("otpType", type);

        if ("phone".equals(type)) {
            smsService.sendOtp(user.getPhone(), otp);
        }

        return "redirect:/verify-otp-change";
    }

    @GetMapping("/change-password")
    public String changePassword(HttpSession session) {

        User user = (User) session.getAttribute("loggedUser");

        String otp = String.valueOf((int)(Math.random() * 900000) + 100000);
        smsService.sendOtp(user.getPhone(), otp);

        session.setAttribute("passwordOtp", otp);
        return "verify-password-otp";
    }


}
