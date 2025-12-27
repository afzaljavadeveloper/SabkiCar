package com.example.SabkiCar.ride.controller;

import com.example.SabkiCar.booking.model.Booking;
import com.example.SabkiCar.booking.repository.BookingRepository;
import com.example.SabkiCar.ride.model.RideSearchResultDTO;
import com.example.SabkiCar.ride.repository.RidePriceRepository;
import com.example.SabkiCar.ride.repository.RideRepository;
import com.example.SabkiCar.ride.service.RideSearchService;
import com.example.SabkiCar.user.model.User;
import com.example.SabkiCar.user.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.List;

@Controller
public class PassengerRideController {

    private final RideSearchService rideSearchService;
    private final UserService userService;
    private final RideRepository rideRepository;
    private final RidePriceRepository ridePriceRepository;
    private final BookingRepository bookingRepository;

    public PassengerRideController(
            RideSearchService rideSearchService,
            UserService userService,
            RideRepository rideRepository,
            RidePriceRepository ridePriceRepository,
            BookingRepository bookingRepository
    ) {
        this.rideSearchService = rideSearchService;
        this.userService = userService;
        this.rideRepository = rideRepository;
        this.ridePriceRepository = ridePriceRepository;
        this.bookingRepository=bookingRepository;
    }

    // ✅ Search page
    @GetMapping("/passenger")
    public String searchPage(HttpSession session, Model model) {

        User loggedUser = (User) session.getAttribute("loggedUser");
        if (loggedUser == null) {
            return "redirect:/login?error=not_logged_in";
        }

        // ✅ REQUIRED for HTML (user.firstName)
        model.addAttribute("user", loggedUser);

        return "Passenger/search";
    }

    // ✅ SEARCH METHOD (DO NOT CHANGE URL)
    @GetMapping("/passenger/search")
    public String searchRides(
            @RequestParam String source,
            @RequestParam String destination,
            @RequestParam String date,
            Model model,
            HttpSession session
    ) {

        User loggedUser = (User) session.getAttribute("loggedUser");
        if (loggedUser == null) {
            return "redirect:/login?error=not_logged_in";
        }

        LocalDate travelDate = LocalDate.parse(date);

        List<RideSearchResultDTO> rides =
                rideSearchService.searchRide(source, destination, travelDate);

        model.addAttribute("user", loggedUser);
        model.addAttribute("rides", rides);
        model.addAttribute("source", source);
        model.addAttribute("destination", destination);
        model.addAttribute("date", date);

        return "Passenger/ride-results";
    }

    @GetMapping("/yourRides")
    public String yourRides(HttpSession session, Model model) {

        User loggedUser = (User) session.getAttribute("loggedUser");
        if (loggedUser == null) {
            return "redirect:/login?error=not_logged_in";
        }

        List<Booking> bookings =
                bookingRepository.findByUserOrderByIdDesc(loggedUser);

        model.addAttribute("bookings", bookings);

        return "Passenger/yourRides";
    }
}
