package com.example.SabkiCar.rideWaiting;

import com.example.SabkiCar.ride.model.Ride;
import com.example.SabkiCar.user.model.User;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "ride_waiting_list")
public class RideWaiting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Ride ride;

    @ManyToOne
    private User user;

    private LocalDateTime joinedAt;
}
