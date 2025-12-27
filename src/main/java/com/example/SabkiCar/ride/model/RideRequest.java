
package com.example.SabkiCar.ride.model;

import lombok.Data;

@Data
public class RideRequest {

    private String source;
    private String destination;
    private String stops;   // instead of List<String>
    private String travelDate;
    private String travelTime;
    private String carType;
    private String carNumber;
    private int availableSeats;
    private double price;


}
