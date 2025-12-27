package com.example.SabkiCar.ride.model;

import lombok.Data;

@Data
public class Segment {
    private String from;
    private String to;
    private Double km = 0.0;
    private Double price = 0.0;

    // getters and setters
    public Double getKm() { return km != null ? km : 0.0; }
    public Double getPrice() { return price != null ? price : 0.0; }
}
