package com.example.SabkiCar.booking.service;

import com.example.SabkiCar.booking.model.Booking;
import com.example.SabkiCar.booking.repository.BookingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RideReminderService {

    private final BookingRepository bookingRepository;
    private final JavaMailSender mailSender;

    // ⏰ Runs every 10 minutes
    @Scheduled(fixedRate = 60000) // every 1 minute
    public void sendRideReminders() {

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime reminderDateTime = now.plusMinutes(30);

        LocalDate travelDate = reminderDateTime.toLocalDate();
        LocalTime targetTime = reminderDateTime.toLocalTime();

        // ±1 minute window (important!)
        LocalTime fromTime = targetTime.minusMinutes(1);
        LocalTime toTime = targetTime.plusMinutes(1);

        List<Booking> bookings =
                bookingRepository.findConfirmedBookingsForReminder(
                        travelDate, fromTime, toTime
                );

        for (Booking booking : bookings) {
            sendReminderEmail(booking);
            booking.setReminderSent(true); // 🔒 avoid duplicate mails
            bookingRepository.save(booking);
        }
    }


    private void sendReminderEmail(Booking booking) {

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(booking.getUser().getEmail());
        message.setSubject("⏰ Ride Reminder");

        message.setText(
                "Hello " + booking.getUser().getFirstName() + ",\n\n" +
                        "⏰ This is a reminder for your upcoming ride.\n\n" +
                        "From: " + booking.getBookedSource() + "\n" +
                        "To: " + booking.getBookedDestination() + "\n" +
                        "Time: " + booking.getRide().getTravelTime() + "\n\n" +
                        "Please be on time 🚗\n\n" +
                        "SabkiCar Team"
        );

        mailSender.send(message);
    }
}
