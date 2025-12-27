package com.example.SabkiCar.rideWaiting;

import com.example.SabkiCar.ride.model.Ride;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RideWaitingRepository
        extends JpaRepository<RideWaiting, Long> {

    List<RideWaiting> findByRideOrderByJoinedAtAsc(Ride ride);
}
