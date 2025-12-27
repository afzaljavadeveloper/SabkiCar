package com.example.SabkiCar.ride.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "ride_prices")
public class RidePrice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fromLocation;
    private String toLocation;

    @Column(nullable = false)
    private Double km;
    private Double price;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ride_id")
    private Ride ride;
}
