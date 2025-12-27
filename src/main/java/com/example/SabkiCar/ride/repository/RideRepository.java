package com.example.SabkiCar.ride.repository;

import com.example.SabkiCar.user.model.User;
import com.example.SabkiCar.ride.model.Ride;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
@Repository
public interface RideRepository extends JpaRepository<Ride, Long> {

    Optional<Ride> findTopByUserOrderByIdDesc(User user);

    @Query(
            value = """
    SELECT DISTINCT r.*
    FROM rides r
    WHERE
        -- direct ride
        (
            LOWER(TRIM(r.source)) = LOWER(TRIM(:source))
            AND LOWER(TRIM(r.destination)) = LOWER(TRIM(:destination))
        )
        OR
        (
            r.id IN (
                SELECT rp1.ride_id
                FROM ride_prices rp1
                JOIN ride_prices rp2
                  ON rp1.ride_id = rp2.ride_id
                WHERE
                    LOWER(TRIM(rp1.from_location)) = LOWER(TRIM(:source))
                    AND LOWER(TRIM(rp2.to_location)) = LOWER(TRIM(:destination))
            )
        )
    """,
            nativeQuery = true
    )
    List<Ride> searchRide(
            @Param("source") String source,
            @Param("destination") String destination
    );

    List<Ride> findAllByTravelDate(LocalDate travelDate);



    List<Ride> findByUser(User user);

    List<Ride> findByUserAndClosedFalseOrderByIdDesc(User user);

    @Modifying
    @Transactional
    @Query("""
    update Ride r
    set r.closed = true,
        r.status = 'CANCELLED'
    where r.id = :id
""")
    void closeRide(@Param("id") Long id);

    @Modifying
    @Transactional
    @Query("""
    update Ride r
    set r.closed = true,
        r.status = 'CLOSED'
    where r.closed = false
      and r.status = 'ACTIVE'
      and (
          r.travelDate < CURRENT_DATE
          or (r.travelDate = CURRENT_DATE and r.travelTime < CURRENT_TIME)
      )
""")
    int autoCloseCompletedRides();


}

