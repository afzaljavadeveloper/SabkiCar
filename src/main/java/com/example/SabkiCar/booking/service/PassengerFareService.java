package com.example.SabkiCar.booking.service;

import com.example.SabkiCar.ride.model.RidePrice;
import com.example.SabkiCar.ride.repository.RidePriceRepository;
import org.springframework.stereotype.Service;

@Service
public class PassengerFareService {

    private final RidePriceRepository ridePriceRepository;

    public PassengerFareService(RidePriceRepository ridePriceRepository) {
        this.ridePriceRepository = ridePriceRepository;
    }

    public RidePrice getSegmentFare(Long rideId, String from, String to) {
        return ridePriceRepository
                .findByRideIdAndFromLocationAndToLocation(rideId, from, to);
    }
}
