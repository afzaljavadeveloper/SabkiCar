package com.example.SabkiCar.ride.controller;

import com.example.SabkiCar.ride.model.FareSubmitRequest;
import com.example.SabkiCar.ride.model.Ride;
import com.example.SabkiCar.ride.model.RideRequest;
import com.example.SabkiCar.ride.repository.RideRepository;
import com.example.SabkiCar.ride.service.FareService;
import com.example.SabkiCar.ride.service.RideSaveService;
import com.example.SabkiCar.user.model.User;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Controller
public class OfferedRideController {

    private final FareService fareService;
    private final RideSaveService rideSaveService;
    private final RideRepository rideRepository;

    public OfferedRideController(
            FareService fareService,
            RideSaveService rideSaveService,
            RideRepository rideRepository
    ) {
        this.fareService = fareService;
        this.rideSaveService = rideSaveService;
        this.rideRepository = rideRepository;
    }

    // PAGE 1
    @GetMapping("/offer-ride")
    public String offerRide(HttpSession session) {
        if (session.getAttribute("loggedUser") == null) {
            return "redirect:/login";
        }
        return "offer/offer-ride";
    }

    // PAGE 2
    @PostMapping("/review-ride")
    public String reviewRide(
            @ModelAttribute RideRequest rideRequest,
            Model model,
            HttpSession session
    ) throws Exception {

        User loggedUser = (User) session.getAttribute("loggedUser");
        if (loggedUser == null) {
            return "redirect:/login";
        }

        Ride ride = new Ride();
        ride.setSource(rideRequest.getSource());
        ride.setDestination(rideRequest.getDestination());
        ride.setStops(parseStops(rideRequest.getStops()));
        ride.setAvailableSeats(rideRequest.getAvailableSeats());
        ride.setTotalSeats(ride.getAvailableSeats());
        ride.setCarType(rideRequest.getCarType());
        ride.setCarNumber(rideRequest.getCarNumber());
        ride.setDriver(loggedUser);
        ride.setTravelDate(LocalDate.parse(rideRequest.getTravelDate()));
        ride.setTravelTime(LocalTime.parse(rideRequest.getTravelTime()));
        ride.setStatus("ACTIVE");

     //    ✅ STORE FULL RIDE IN SESSION
        session.setAttribute("CURRENT_RIDE", ride);

        Map<String, Object> fareData = fareService.calculateFare(
                ride.getSource(),
                ride.getDestination(),
                ride.getStops(),
                rideRequest.getPrice()
        );

        model.addAttribute("fare", fareData);
        return "offer/review-ride";
    }

    // FINAL SUBMIT
    @PostMapping("/final-submit")
    @Transactional
    @ResponseBody
    public String submitFare(
            @RequestBody FareSubmitRequest request,
            HttpSession session
    ) {
        Ride ride = (Ride) session.getAttribute("CURRENT_RIDE");
        System.out.println("Segments size = " + request.getSegments().size());

        if (ride == null) {
            return "/created?error=already-submitted";
        }

        User loggedUser = (User) session.getAttribute("loggedUser");
        if (loggedUser == null) {
            return "/login";
        }

        ride.setUser(loggedUser);
        ride.setDriver(loggedUser);
        ride.setPrice(request.getTotalPrice());

        // ✅ NOW SAVE
        rideSaveService.saveRideWithPrices(ride, request);

        session.removeAttribute("CURRENT_RIDE");

        return "/created?success=true";
    }



    // SUCCESS PAGE
    @GetMapping("/created")
    public String myOfferedRides(
            Model model,
            HttpSession session,
            @RequestParam(required = false) String success,
            @RequestParam(required = false) String error
    ) {
        User loggedUser = (User) session.getAttribute("loggedUser");
        if (loggedUser == null) {
            return "redirect:/login";
        }

        model.addAttribute(
                "rides",
                rideRepository.findByUser(loggedUser)
        );

        if (success != null) {
            model.addAttribute("successMsg", "Ride published successfully 🚗");
        }
        if (error != null) {
            model.addAttribute("errorMsg", "Ride already submitted");
        }

        return "offer/myOfferedRides";
    }

    private List<String> parseStops(String rawStops) {
        List<String> stops = new ArrayList<>();
        if (rawStops != null && !rawStops.isEmpty()) {
            String[] parts = rawStops.split(",");
            for (int i = 0; i < parts.length - 1; i += 2) {
                stops.add(parts[i].trim() + ", " + parts[i + 1].trim());
            }
        }
        return stops;
    }
}
