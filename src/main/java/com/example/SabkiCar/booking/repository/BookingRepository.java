package com.example.SabkiCar.booking.repository;

import com.example.SabkiCar.booking.model.Booking;
import com.example.SabkiCar.user.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;


@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    @Query("""
    SELECT b FROM Booking b
    WHERE b.status = 'CONFIRMED'
      AND b.reminderSent = false
      AND b.ride.travelDate = :travelDate
      AND b.ride.travelTime BETWEEN :fromTime AND :toTime
""")
    List<Booking> findConfirmedBookingsForReminder(
            @Param("travelDate") LocalDate travelDate,
            @Param("fromTime") LocalTime fromTime,
            @Param("toTime") LocalTime toTime
    );

    // ✅ Fetch passenger bookings (latest first)
    List<Booking> findByUserOrderByIdDesc(User user);
}

