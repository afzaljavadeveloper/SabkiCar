package com.example.SabkiCar.ride.repository;

import com.example.SabkiCar.booking.model.RideBooking;
import com.example.SabkiCar.user.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RideBookingRepository extends JpaRepository<RideBooking, Long> {

    List<RideBooking> findByUser(User user);
}
