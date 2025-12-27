package com.example.SabkiCar.admin.controller;

import com.example.SabkiCar.admin.entity.Admin;
import com.example.SabkiCar.admin.repository.AdminRepository;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin")
public class AdminAuthController {

    private final AdminRepository adminRepository;

    @GetMapping("/admin/login")
    public String loginPage() {
        return "admin/login";
    }

    @PostMapping("/admin/login")
    public String doLogin(@RequestParam String email,
                          @RequestParam String password,
                          HttpSession session,
                          Model model) {

        var opt = adminRepository.findByEmail(email);
        if (opt.isEmpty()) {
            model.addAttribute("error", "Admin not found");
            return "admin/login";
        }
        Admin admin = opt.get();
        if (!admin.getPassword().equals(password)) {
            model.addAttribute("error", "Wrong password");
            return "admin/login";
        }
        session.setAttribute("admin", admin);
        return "redirect:/admin";
    }

    @GetMapping("/admin/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/admin/login?logout";
    }
}
