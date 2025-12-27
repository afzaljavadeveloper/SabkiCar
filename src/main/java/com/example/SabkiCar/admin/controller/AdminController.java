package com.example.SabkiCar.admin.controller;

import com.example.SabkiCar.user.model.User;
import com.example.SabkiCar.ride.model.Ride;
import com.example.SabkiCar.booking.model.Booking;
import com.example.SabkiCar.user.repository.UserRepository;
import com.example.SabkiCar.ride.repository.RideRepository;
import com.example.SabkiCar.booking.repository.BookingRepository;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class AdminController {

    private final UserRepository userRepository;
    private final RideRepository rideRepository;
    private final BookingRepository bookingRepository;

    // ---------------------------------------------------------
    // 🔐 Admin Dashboard
    // ---------------------------------------------------------
    @GetMapping("/admin")
    public String adminHome(HttpSession session) {

        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }

        return "admin/dashboard";
    }

    // ---------------------------------------------------------
    // 👤 Manage Users Page
    // ---------------------------------------------------------
    @GetMapping("/admin/users")
    public String manageUsers(Model model, HttpSession session) {

        if (session.getAttribute("admin") == null)
            return "redirect:/admin/login";

        List<User> users = userRepository.findAll();
        model.addAttribute("users", users);

        return "admin/users";
    }

    // ---------------------------------------------------------
    // ✏ Edit User Page
    // ---------------------------------------------------------
    @GetMapping("/admin/useredit")
    public String editUser(@RequestParam Long id, Model model, HttpSession session) {

        if (session.getAttribute("admin") == null)
            return "redirect:/admin/login";

        User user = userRepository.findById(id).orElse(null);
        model.addAttribute("Login", user);

        return "admin/useredit";
    }

    @PostMapping("/admin/useredit")
    public String updateUser(@ModelAttribute User user) {
        userRepository.save(user);
        return "redirect:/admin/users?updated";
    }

    // ---------------------------------------------------------
    // 🚗 Manage Rides
    // ---------------------------------------------------------
    @GetMapping("/admin/rides")
    public String manageRides(Model model, HttpSession session) {

        if (session.getAttribute("admin") == null)
            return "redirect:/admin/login";

        List<Ride> rides = rideRepository.findAll();
        model.addAttribute("rides", rides);

        return "admin/rides";
    }

    // ---------------------------------------------------------
    // 📦 Manage Bookings
    // ---------------------------------------------------------
    @GetMapping("/admin/booking")
    public String manageBooking(Model model, HttpSession session) {

        if (session.getAttribute("admin") == null)
            return "redirect:/admin/login";

        List<Booking> list = bookingRepository.findAll();
        model.addAttribute("bookings", list);

        return "admin/booking";
    }
    @GetMapping("/admin/users/edit/{id}")
    public String editUser(@PathVariable Long id, Model model) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        model.addAttribute("Login", user);
        return "admin/Login-edit"; // templates/admin/Login-edit.html
    }

    // Handle update

}
