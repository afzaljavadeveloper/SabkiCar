package com.example.SabkiCar.auth.controller;

import com.example.SabkiCar.user.model.User;
import com.example.SabkiCar.user.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Controller
@RequestMapping
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    /* ===== LOGIN ===== */
    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String logout,
                            Model model) {
        if (logout != null) {
            model.addAttribute("success", "Logged out successfully");
        }
        return "Signin/login";
    }

    @PostMapping("/login")
    public String login(
            @RequestParam String username,
            @RequestParam String password,
            HttpSession session,
            Model model) {

        Optional<User> userOpt = username.contains("@")
                ? userService.findByEmail(username.toLowerCase())
                : userService.findByPhone(username.trim());

        if (userOpt.isEmpty()) {
            model.addAttribute("error", "Account not found");
            return "Signin/login";
        }

        User user = userOpt.get();

        if (!password.equals(user.getPassword())) {
            model.addAttribute("error", "Incorrect password");
            return "Signin/login";
        }

        // ✅ STORE USER IN SESSION
        session.setAttribute("loggedUser", user);
        session.setMaxInactiveInterval(24 * 60 * 60); // optional

        return "redirect:/userHome";
    }



    /* ===== LOGOUT ===== */
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login?logout=true";
    }
}
