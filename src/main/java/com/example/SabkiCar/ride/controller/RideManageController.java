package com.example.SabkiCar.ride.controller;

import com.example.SabkiCar.ride.model.Ride;
import com.example.SabkiCar.ride.repository.RideRepository;
import com.example.SabkiCar.ride.service.RideSaveService;
import com.example.SabkiCar.user.model.User;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/rides")
@RequiredArgsConstructor
public class RideManageController {

    private final RideRepository rideRepository;
    private final RideSaveService rideService;

    /* =========================
       SHOW MY OFFERED RIDES
       ========================= */
    @GetMapping("/my")
    public String myOfferedRides(HttpSession session, Model model) {

        User user = (User) session.getAttribute("loggedUser");
        if (user == null) return "redirect:/login";

        List<Ride> rides =
                rideRepository.findByUserAndClosedFalseOrderByIdDesc(user);


        model.addAttribute("rides", rides);
        return "offer/myOfferedRides";
    }

    /* =========================
       EDIT RIDE PAGE
       ========================= */
    @GetMapping("/edit/{id}")
    public String editRide(@PathVariable Long id,
                           HttpSession session,
                           Model model) {

        User user = (User) session.getAttribute("loggedUser");
        if (user == null) return "redirect:/login";

        Ride ride = rideRepository.findById(id).orElse(null);
        if (ride == null || !ride.getUser().getId().equals(user.getId())) {
            return "redirect:/rides/my";
        }

        model.addAttribute("ride", ride);
        return "Passenger/editRide";
    }

    /* =========================
       UPDATE RIDE
       ========================= */
    @PostMapping("/update")
    public String updateRide(
            @RequestParam Long rideId,
            @RequestParam int availableSeats,
            @RequestParam double price,
            @RequestParam(required = false) List<String> stops,
            HttpSession session
    ) {

        User user = (User) session.getAttribute("loggedUser");
        if (user == null) return "redirect:/login";

        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new RuntimeException("Ride not found"));

        // 🔐 Security: only owner can edit
        if (!ride.getUser().getId().equals(user.getId())) {
            return "redirect:/login";
        }

        // ✅ Update ONLY editable fields
        ride.setAvailableSeats(availableSeats);
        ride.setPrice(price);

        if (stops != null) {
            ride.setStops(stops);
        }

        // ❌ DO NOT touch travelTime, travelDate, source, destination

        rideRepository.save(ride);

        return "redirect:/rides/my";
    }

    @PostMapping("/delete/{id}")
    @Transactional
    public String closeRide(@PathVariable Long id, HttpSession session) {

        User user = (User) session.getAttribute("loggedUser");
        if (user == null) return "redirect:/login";

        Ride ride = rideRepository.findById(id).orElse(null);

        if (ride == null || !ride.getUser().getId().equals(user.getId())) {
            return "redirect:/rides/my";
        }

        // 🔴 Block closing ONLY if ride is FULL
        if (ride.getAvailableSeats() == 0) {
            return "redirect:/rides/my?booked";
        }

        rideRepository.closeRide(id);

        return "redirect:/rides/my?closed";
    }




}
