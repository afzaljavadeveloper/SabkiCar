package com.example.SabkiCar.ride.service;

import com.example.SabkiCar.ride.model.FareSubmitRequest;
import com.example.SabkiCar.ride.model.Ride;
import com.example.SabkiCar.ride.model.RidePrice;
import com.example.SabkiCar.ride.model.Segment;
import com.example.SabkiCar.ride.repository.RidePriceRepository;
import com.example.SabkiCar.ride.repository.RideRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class RideSaveService {

    private final RideRepository rideRepository;
    private final RidePriceRepository ridePriceRepository;

    public RideSaveService(RideRepository rideRepository,
                           RidePriceRepository ridePriceRepository) {
        this.rideRepository = rideRepository;
        this.ridePriceRepository=ridePriceRepository;
    }

    @Transactional
    public void saveRideWithPrices(Ride ride, FareSubmitRequest request) {

        // 1️⃣ Save ride first
        rideRepository.save(ride);

        // 2️⃣ Save each segment as RidePrice
        for (Segment seg : request.getSegments()) {

            RidePrice rp = new RidePrice();
            rp.setRide(ride);

            // 🔥 THESE 4 LINES ARE MANDATORY
            rp.setFromLocation(seg.getFrom());
            rp.setToLocation(seg.getTo());
            rp.setKm(seg.getKm());          // ✅ THIS WAS NULL
            rp.setPrice(seg.getPrice());

            ridePriceRepository.save(rp);
        }
    }

    public void deleteRide(Long rideId, String username) {
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new RuntimeException("Ride not found"));


        rideRepository.delete(ride);
    }

}
