package com.example.SabkiCar.ride.service;

import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class FareService {

    private final DistanceService distanceService;

    public FareService(DistanceService distanceService) {
        this.distanceService = distanceService;
    }

    public Map<String, Object> calculateFare(
            String source,
            String destination,
            List<String> stops,
            double totalPrice
    ) throws Exception {

        // Build full ordered list
        List<String> points = new ArrayList<>();
        points.add(source);

        if (stops != null) {
            for (String stop : stops) {
                if (stop != null && !stop.isBlank()) {
                    points.add(stop.trim());
                }
            }
        }

        points.add(destination);

        // 1. get consecutive segment distances
        List<Double> segmentKms = distanceService.calculateSegmentKm(points);

        // 2. prefix sum for O(1) pair distance
        List<Double> prefix = new ArrayList<>();
        double running = 0;
        prefix.add(0.0);

        for (double d : segmentKms) {
            running += d;
            prefix.add(running);
        }

        double totalKm = running;

        double ratePerKm = totalPrice / totalKm;

        List<Map<String, Object>> breakdown = new ArrayList<>();

        // 3. ALL ordered pairs i < j
        for (int i = 0; i < points.size(); i++) {
            for (int j = i + 1; j < points.size(); j++) {

                double km = prefix.get(j) - prefix.get(i);
                double price = Math.round(km * ratePerKm);

                Map<String, Object> row = new HashMap<>();
                row.put("from", points.get(i));
                row.put("to", points.get(j));
                row.put("km", round1(km));
                row.put("price", price);

                // only the full trip is non-editable
                boolean isTotal = (i == 0 && j == points.size() - 1);
                row.put("editable", !isTotal);

                breakdown.add(row);
            }
        }

        // 4. Response
        Map<String, Object> resp = new HashMap<>();
        resp.put("totalKm", round1(totalKm));
        resp.put("totalPrice", Math.round(totalPrice));
        resp.put("breakdown", breakdown);

        return resp;
    }

    private double round1(double v) {
        return Math.round(v * 10.0) / 10.0;
    }
}
