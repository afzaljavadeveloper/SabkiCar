package com.example.SabkiCar.booking.controller;

import com.example.SabkiCar.booking.model.Booking;
import com.example.SabkiCar.booking.repository.BookingRepository;
import com.example.SabkiCar.booking.service.BookingService;
import com.example.SabkiCar.ride.model.Ride;
import com.example.SabkiCar.ride.repository.RideRepository;
import com.example.SabkiCar.ride.service.RideTimeCalculator;
import com.example.SabkiCar.user.model.User;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;
    private final RideRepository rideRepository;
    private final BookingRepository bookingRepository;
    private final RideTimeCalculator rideTimeCalculator;

    // ✅ BOOK RIDE
    @PostMapping("/bookRide/{rideId}")
    public String bookRide(
            @PathVariable Long rideId,
            @RequestParam String source,
            @RequestParam String destination,
            @RequestParam double price,
            HttpSession session,
            Model model
    ) {

        User loggedUser = (User) session.getAttribute("loggedUser");
        if (loggedUser == null) {
            return "redirect:/login";
        }

        try {
            Ride ride = rideRepository.findById(rideId)
                    .orElseThrow(() -> new RuntimeException("Ride not found"));

            // ❌ Prevent self booking
            if (ride.getDriver().getId().equals(loggedUser.getId())) {
                throw new IllegalStateException("SELF_BOOKING_NOT_ALLOWED");
            }

            // ✅ Build full route
            List<String> fullRoute = new ArrayList<>();
            fullRoute.add(ride.getSource());
            if (ride.getStops() != null) fullRoute.addAll(ride.getStops());
            fullRoute.add(ride.getDestination());

            // ✅ Calculate pickup & drop time
            LocalTime pickupTime = rideTimeCalculator.calculatePickupTime(
                    ride.getTravelTime(),
                    ride.getRoutePrices(),
                    fullRoute,
                    source
            );

            LocalTime dropTime = rideTimeCalculator.calculateDropTime(
                    pickupTime,
                    ride.getRoutePrices(),
                    fullRoute,
                    source,
                    destination
            );

            // ✅ Create booking
            Booking booking = new Booking();
            booking.setRide(ride);
            booking.setUser(loggedUser);
            booking.setPassenger(loggedUser);
            booking.setBookedSource(source);
            booking.setBookedDestination(destination);
            booking.setBookedPrice(price);
            booking.setStatus("CONFIRMED");
            booking.setBookingTime(LocalDateTime.now());

            // 🔥 THIS FIXES YOUR ISSUE
            booking.setPickupTime(pickupTime);
            booking.setDropTime(dropTime);

            bookingRepository.save(booking);

            return "redirect:/yourRides";

        } catch (IllegalStateException e) {

            if ("SELF_BOOKING_NOT_ALLOWED".equals(e.getMessage())) {
                model.addAttribute("message", "⚠ You cannot book your own ride.");
                return "Passenger/bookFailed";
            }

            model.addAttribute("message", "❌ Booking failed");
            return "Passenger/bookFailed";
        }
    }

    // ✅ CANCEL BOOKING
    @PostMapping("/cancelRide/{bookingId}")
    public String cancelRide(@PathVariable Long bookingId, HttpSession session) {

        User loggedUser = (User) session.getAttribute("loggedUser");
        if (loggedUser == null) {
            return "redirect:/login";
        }


        bookingService.cancelBooking(bookingId, loggedUser);

        return "redirect:/yourRides";
    }
}
