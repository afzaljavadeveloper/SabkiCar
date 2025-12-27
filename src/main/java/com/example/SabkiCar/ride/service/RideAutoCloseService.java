package com.example.SabkiCar.ride.service;

import com.example.SabkiCar.ride.repository.RideRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class RideAutoCloseService {

    private final RideRepository rideRepository;

    public RideAutoCloseService(RideRepository rideRepository) {
        this.rideRepository = rideRepository;
    }

    @Scheduled(fixedRate = 300000) // every 5 minutes
    public void closeCompletedRides() {
        int count = rideRepository.autoCloseCompletedRides();
        if (count > 0) {
            System.out.println("Auto-closed rides: " + count);
        }
    }
}
