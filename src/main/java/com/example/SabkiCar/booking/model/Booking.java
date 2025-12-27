package com.example.SabkiCar.booking.model;

import com.example.SabkiCar.user.model.User;
import com.example.SabkiCar.ride.model.Ride;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Data
@Table(name = "bookings")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "ride_id", nullable = false)
    private Ride ride;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    @Column(nullable = false)
    private double km;
    @Column(nullable = false)
    private double bookedPrice;
    private String bookedSource;
    private String bookedDestination;
    private String status; // CONFIRMED or CANCELLED
    private LocalDateTime bookingTime;
    @ManyToOne
    @JoinColumn(name = "passenger_id", nullable = false)
    private User passenger;
    @Column(nullable = false)
    private boolean reminderSent = false;
    private LocalTime pickupTime;
    private LocalTime dropTime;

}
