package com.example.SabkiCar.ride.model;

import com.example.SabkiCar.user.model.User;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalTime;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@Table(name = "rides")
public class Ride {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String source;
    private String destination;
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "ride_stops", joinColumns = @JoinColumn(name = "ride_id"))
    @Column(name = "stop")
    private List<String> stops;
    private double price;
    @Column(nullable = false)
    private int availableSeats;
    @Column(nullable = false)
    private int totalSeats;
    private String carType; // HATCHBACK / SEDAN / SUV
    private String carNumber;
    private LocalDate travelDate;
    @Column(nullable = false)
    private LocalTime travelTime;
    private String status;
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "driver_id")
    private User driver;   // simple string
    private boolean closed = false;

    @OneToMany(mappedBy = "ride", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RidePrice> routePrices = new ArrayList<>();


    public List<RidePrice> getRoutePrices() {
        return routePrices;
    }

}
