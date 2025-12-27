package com.example.SabkiCar.ride.model;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class RideSearchResultDTO {

    private Long rideId;
    private String rideNumber;

    private String displaySource;
    private String displayDestination;

    private String stopsText;

    private double calculatedPrice;

    private String driverName;
    private Long driverId;

    private LocalDate travelDate;
    private LocalTime travelTime;
    // ✅ ADD THESE
    private LocalTime pickupTime;
    private LocalTime dropTime;
    private int availableSeats;
}
