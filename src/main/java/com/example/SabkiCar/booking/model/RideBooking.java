package com.example.SabkiCar.booking.model;

import com.example.SabkiCar.user.model.User;
import com.example.SabkiCar.ride.model.Ride;
import com.example.SabkiCar.ride.model.RideStatus;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Entity
@Data
public class RideBooking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Who booked
    @ManyToOne
    private User user;

    // Which ride booked
    @ManyToOne
    private Ride ride;

    private LocalDate bookingDate = LocalDate.now();

    @Enumerated(EnumType.STRING)
    private RideStatus status = RideStatus.BOOKED;
}
