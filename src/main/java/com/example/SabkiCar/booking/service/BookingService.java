package com.example.SabkiCar.booking.service;

import com.example.SabkiCar.booking.model.Booking;
import com.example.SabkiCar.booking.repository.BookingRepository;
import com.example.SabkiCar.ride.model.Ride;
import com.example.SabkiCar.ride.model.RidePrice;
import com.example.SabkiCar.ride.repository.RideRepository;
import com.example.SabkiCar.ride.service.RideTimeCalculator;
import com.example.SabkiCar.user.model.User;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final RideRepository rideRepository;
    private final BookingRepository bookingRepository;
    private final JavaMailSender mailSender;
    private final RideTimeCalculator rideTimeCalculator;

    // 🎟 Book a ride
    @Transactional
    public boolean bookRide(Long rideId, User bookingUser, String source, String destination, double price) {

        Ride ride = rideRepository.findById(rideId).orElse(null);
        if (ride == null) return false;

        if (ride.getUser().getId().equals(bookingUser.getId())) {
            throw new IllegalStateException("SELF_BOOKING_NOT_ALLOWED");
        }

        // build correct ordered full route once
        List<String> fullRoute = new ArrayList<>();
        fullRoute.add(ride.getSource());
        if (ride.getStops() != null) fullRoute.addAll(ride.getStops());
        fullRoute.add(ride.getDestination());

        int fromIndex = fullRoute.indexOf(source);
        int toIndex = fullRoute.indexOf(destination);

        if (fromIndex == -1 || toIndex == -1 || fromIndex >= toIndex) {
            throw new IllegalStateException("INVALID_ROUTE");
        }

        double km = 0;
        double bookedPrice = 0;

        for (int i = fromIndex; i < toIndex; i++) {

            String segFrom = fullRoute.get(i);
            String segTo = fullRoute.get(i + 1);

            for (RidePrice rp : ride.getRoutePrices()) {
                if (rp.getFromLocation().equalsIgnoreCase(segFrom)
                        && rp.getToLocation().equalsIgnoreCase(segTo)) {

                    km += rp.getKm();
                    bookedPrice += rp.getPrice();
                    break;
                }
            }
        }

        if (ride.getAvailableSeats() <= 0) return false;

        // ✅ Use REQUEST VALUES not empty booking fields
        String bookedSource = source;
        String bookedDestination = destination;

        // ✅ calculate pickup time from ride start time
        LocalTime pickupTime =
                rideTimeCalculator.calculatePickupTime(
                        ride.getTravelTime(),
                        ride.getRoutePrices(),
                        fullRoute,
                        bookedSource
                );

        LocalTime dropTime =
                rideTimeCalculator.calculateDropTime(
                        pickupTime,
                        ride.getRoutePrices(),
                        fullRoute,
                        bookedSource,
                        bookedDestination
                );

        Booking booking = new Booking();
        booking.setRide(ride);
        booking.setUser(bookingUser);
        booking.setPassenger(bookingUser);
        booking.setBookedSource(bookedSource);
        booking.setBookedDestination(bookedDestination);
        booking.setStatus("CONFIRMED");
        booking.setBookingTime(LocalDateTime.now());
        booking.setKm(km);
        booking.setBookedPrice(bookedPrice);
        booking.setPickupTime(pickupTime);
        booking.setDropTime(dropTime);

        bookingRepository.save(booking);

        ride.setAvailableSeats(ride.getAvailableSeats() - 1);
        if (ride.getAvailableSeats() == 0) ride.setStatus("FULL");

        rideRepository.save(ride);

        return true;
    }


    // Cancel booking
    @Transactional
    public void cancelBooking(Long bookingId, User loggedUser) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        if (!booking.getUser().getId().equals(loggedUser.getId())) {
            throw new IllegalStateException("NOT_ALLOWED");
        }

        if ("CANCELLED".equals(booking.getStatus())) return;

        booking.setStatus("CANCELLED");
        bookingRepository.save(booking);

        // Restore seat
        Ride ride = booking.getRide();
        ride.setAvailableSeats(ride.getAvailableSeats() + 1);
        ride.setStatus("ACTIVE");
        rideRepository.save(ride);

        // Emails optional
    }

    private void sendEmailToRideOwner(Ride ride, User bookedUser) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(ride.getUser().getEmail());
            message.setSubject("🚗 Your ride has been booked!");
            message.setText("Passenger: " + bookedUser.getFirstName() +
                    "\nFrom: " + ride.getSource() +
                    "\nTo: " + ride.getDestination() +
                    "\nRemaining Seats: " + ride.getAvailableSeats());
            mailSender.send(message);
        } catch (Exception ignored) {}
    }

    private void sendEmailToPassenger(Ride ride, User passenger, Booking booking) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(passenger.getEmail());
            message.setSubject("🎉 Ride Booking Confirmed!");
            message.setText("Your ride is confirmed!\nFrom: " + booking.getBookedSource() +
                    "\nTo: " + booking.getBookedDestination() +
                    "\nPrice: ₹" + booking.getBookedPrice());
            mailSender.send(message);
        } catch (Exception ignored) {}
    }
}
