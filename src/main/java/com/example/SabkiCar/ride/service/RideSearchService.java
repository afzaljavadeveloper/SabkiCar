package com.example.SabkiCar.ride.service;

import com.example.SabkiCar.ride.model.Ride;
import com.example.SabkiCar.ride.model.RidePrice;
import com.example.SabkiCar.ride.model.RideSearchResultDTO;
import com.example.SabkiCar.ride.repository.RidePriceRepository;
import com.example.SabkiCar.ride.repository.RideRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
public class RideSearchService {

    private final RideRepository rideRepository;
    private final RidePriceRepository ridePriceRepository;
    private final RideTimeCalculator rideTimeCalculator;

    public RideSearchService(
            RideRepository rideRepository,
            RidePriceRepository ridePriceRepository,
            RideTimeCalculator rideTimeCalculator
    ) {
        this.rideRepository = rideRepository;
        this.ridePriceRepository = ridePriceRepository;
        this.rideTimeCalculator = rideTimeCalculator;
    }


    @Transactional
    public List<RideSearchResultDTO> searchRide(String source, String destination, LocalDate date) {

        List<Ride> rides = rideRepository.findAllByTravelDate(date); // fetch rides on date
        List<RideSearchResultDTO> results = new ArrayList<>();

        for (Ride ride : rides) {

            // Build full route
            List<String> fullRoute = new ArrayList<>();
            fullRoute.add(ride.getSource());
            if (ride.getStops() != null) fullRoute.addAll(ride.getStops());
            fullRoute.add(ride.getDestination());

            // Check if source and destination exist in order
            // Normalize & split input words
            List<String> sourceWords = splitWords(source);
            List<String> destWords = splitWords(destination);

            int fromIndex = -1;
            int toIndex = -1;

            for (int i = 0; i < fullRoute.size(); i++) {
                String stop = normalize(fullRoute.get(i));

                if (fromIndex == -1 && allWordsExist(sourceWords, stop)) {
                    fromIndex = i;
                }

                if (fromIndex != -1 && allWordsExist(destWords, stop)) {
                    toIndex = i;
                    break;
                }
            }

// Skip if not found or invalid order
            if (fromIndex == -1 || toIndex == -1 || fromIndex >= toIndex) continue;


            // Calculate consecutive segment price
            double totalPrice = 0;
            for (int i = fromIndex; i < toIndex; i++) {
                String segFrom = fullRoute.get(i);
                String segTo = fullRoute.get(i + 1);

                Optional<RidePrice> rpOpt = ride.getRoutePrices().stream()
                        .filter(rp -> rp.getFromLocation().equalsIgnoreCase(segFrom)
                                && rp.getToLocation().equalsIgnoreCase(segTo))
                        .findFirst();

                if (rpOpt.isPresent()) {
                    totalPrice += rpOpt.get().getPrice();
                } else {
                    // Segment missing in DB
                    System.out.println("Segment missing: " + segFrom + " -> " + segTo);
                }
            }

            // Build DTO
            RideSearchResultDTO dto = new RideSearchResultDTO();
            dto.setRideId(ride.getId());
            dto.setRideNumber("RIDE-" + ride.getId());
            dto.setDriverId(ride.getUser().getId());
            dto.setDriverName(
                    ride.getDriver() != null
                            ? ride.getDriver().getFirstName()
                            : "—"
            );
            dto.setDisplaySource(source);
            dto.setDisplayDestination(destination);
            dto.setStopsText(String.join(" → ", fullRoute));
            dto.setTravelDate(ride.getTravelDate());
            dto.setAvailableSeats(ride.getAvailableSeats());
            dto.setCalculatedPrice(totalPrice);
            LocalTime pickupTime = rideTimeCalculator.calculatePickupTime(
                    ride.getTravelTime(),
                    ride.getRoutePrices(),
                    fullRoute,
                    source
            );

            LocalTime dropTime = rideTimeCalculator.calculateDropTime(
                    pickupTime,
                    ride.getRoutePrices(),
                    fullRoute,
                    source,
                    destination
            );
            System.out.println("Pickup = " + pickupTime);
            System.out.println("Drop time " + dropTime);
            dto.setPickupTime(pickupTime);
            dto.setDropTime(dropTime);
            dto.setTravelTime(ride.getTravelTime());
            results.add(dto);

        }

        return results;
    }
    private String normalize(String text) {
        if (text == null) return "";
        return text.toLowerCase().replace(",", " ").replaceAll("\\s+", " ").trim();
    }

    private List<String> splitWords(String text) {
        return Arrays.stream(normalize(text).split(" "))
                .filter(s -> !s.isEmpty())
                .toList();
    }

    // Check if all search words exist in stop string
    private boolean allWordsExist(List<String> words, String stop) {
        for (String word : words) {
            if (!stop.contains(word)) return false;
        }
        return true;
    }


}
