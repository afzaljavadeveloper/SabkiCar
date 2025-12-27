package com.example.SabkiCar.ride.service;

import com.example.SabkiCar.ride.model.RidePrice;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.List;

@Service
public class RideTimeCalculator {

    private static final double AVG_SPEED_KMPH = 60.0;
    private static final double FARE_PER_KM = 5.0;

    private long minutesFromPrice(double price) {
        double km = price / FARE_PER_KM;
        return Math.round((km / AVG_SPEED_KMPH) * 60);
    }

    public LocalTime calculatePickupTime(LocalTime rideStartTime,
                                         List<RidePrice> prices,
                                         List<String> fullRoute,
                                         String pickup) {

        double priceTillPickup = 0;

        for (int i = 0; i < fullRoute.size() - 1; i++) {

            String from = fullRoute.get(i);
            String to = fullRoute.get(i + 1);

            if (from.equalsIgnoreCase(pickup)) break;

            for (RidePrice rp : prices) {
                if (rp.getFromLocation().equalsIgnoreCase(from)
                        && rp.getToLocation().equalsIgnoreCase(to)) {

                    priceTillPickup += rp.getPrice();
                    break;
                }
            }
        }

        return rideStartTime.plusMinutes(minutesFromPrice(priceTillPickup));
    }


    public LocalTime calculateDropTime(LocalTime pickupTime,
                                       List<RidePrice> prices,
                                       List<String> fullRoute,
                                       String pickup,
                                       String drop) {

        double price = 0;
        boolean started = false;

        for (int i = 0; i < fullRoute.size() - 1; i++) {

            String from = fullRoute.get(i);
            String to = fullRoute.get(i + 1);

            if (from.equalsIgnoreCase(pickup)) started = true;

            if (started) {
                for (RidePrice rp : prices) {
                    if (rp.getFromLocation().equalsIgnoreCase(from)
                            && rp.getToLocation().equalsIgnoreCase(to)) {

                        price += rp.getPrice();
                        break;
                    }
                }
            }

            if (to.equalsIgnoreCase(drop)) break;
        }

        return pickupTime.plusMinutes(minutesFromPrice(price));
    }
}
