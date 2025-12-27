package com.example.SabkiCar.ride.repository;

import com.example.SabkiCar.ride.model.RidePrice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface RidePriceRepository extends JpaRepository<RidePrice, Long> {

    @Query("""
 SELECT rp FROM RidePrice rp
 WHERE LOWER(rp.fromLocation) = LOWER(:from)
   AND LOWER(rp.toLocation) = LOWER(:to)
   AND rp.ride.travelDate = :date
""")
    List<RidePrice> findByRouteAndDate(
            @Param("from") String from,
            @Param("to") String to,
            @Param("date") LocalDate date
    );

    RidePrice findByRideIdAndFromLocationAndToLocation(
            Long rideId,
            String from,
            String to
    );



}
