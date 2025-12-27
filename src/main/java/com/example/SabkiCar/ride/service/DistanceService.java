package com.example.SabkiCar.ride.service;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class DistanceService {

    private static final double AVG_SPEED_KMPH = 40.0; // average driving speed
    private final HttpClient httpClient = HttpClient.newHttpClient();

    // ==========================
    // GEOCODING: get lat/lon from place
    // ==========================
    public double[] getLatLon(String place) throws IOException, InterruptedException {
        String encodedPlace = URLEncoder.encode(place, StandardCharsets.UTF_8);
        String url = "https://nominatim.openstreetmap.org/search?q=" + encodedPlace + "&format=json&limit=1&countrycodes=in";
        URI uri = URI.create(url);

        HttpRequest request = HttpRequest.newBuilder(uri)
                .header("User-Agent", "Java 11 HttpClient")
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        JSONArray arr = new JSONArray(response.body());
        if (arr.isEmpty()) {
            throw new RuntimeException("Location not found: " + place);
        }

        JSONObject obj = arr.getJSONObject(0);
        double lat = obj.getDouble("lat");
        double lon = obj.getDouble("lon");
        return new double[]{lat, lon};
    }

    // ==========================
    // HAVERSINE DISTANCE (straight line)
    // ==========================
    public double calculateKm(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371; // Earth radius km
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat/2) * Math.sin(dLat/2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                        Math.sin(dLon/2) * Math.sin(dLon/2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a));
        return R * c;
    }

    // ==========================
    // DRIVING DISTANCE using OSRM
    // ==========================
    public double getDrivingDistanceKm(String from, String to) throws IOException, InterruptedException {
        double[] fromCoord = getLatLon(from);
        double[] toCoord = getLatLon(to);

        String url = "https://router.project-osrm.org/route/v1/driving/" +
                fromCoord[1] + "," + fromCoord[0] + ";" +
                toCoord[1] + "," + toCoord[0] +
                "?overview=false";

        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .header("User-Agent", "Java 11 HttpClient")
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        JSONObject result = new JSONObject(response.body());

        double meters = result.getJSONArray("routes")
                .getJSONObject(0)
                .getDouble("distance");

        return meters / 1000.0;
    }

    // ==========================
    // SEGMENT DISTANCES (Haversine) for multiple stops
    // ==========================
    public List<Double> calculateSegmentKm(List<String> stops) throws IOException, InterruptedException {
        List<Double> kms = new ArrayList<>();
        for (int i = 0; i < stops.size() - 1; i++) {
            double[] start = getLatLon(stops.get(i));
            double[] end = getLatLon(stops.get(i + 1));
            double km = calculateKm(start[0], start[1], end[0], end[1]);
            kms.add(km);
        }
        return kms;
    }

    // ==========================
    // TOTAL DISTANCE of route
    // ==========================
    public double calculateTotalKm(List<Double> segmentKms) {
        return segmentKms.stream().mapToDouble(Double::doubleValue).sum();
    }

    // ==========================
    // PICKUP TIME calculation
    // ==========================
    public LocalTime calculatePickupTime(LocalTime rideStartTime, List<Double> segmentKms, int fromIndex) {
        double kmTillPickup = 0;
        for (int i = 0; i < fromIndex; i++) {
            kmTillPickup += segmentKms.get(i);
        }
        long minutes = Math.round((kmTillPickup / AVG_SPEED_KMPH) * 60);
        return rideStartTime.plusMinutes(minutes);
    }

    // ==========================
    // DROP TIME calculation
    // ==========================
    public LocalTime calculateDropTime(LocalTime pickupTime, List<Double> segmentKms, int fromIndex, int toIndex) {
        double km = 0;
        for (int i = fromIndex; i < toIndex; i++) {
            km += segmentKms.get(i);
        }
        long minutes = Math.round((km / AVG_SPEED_KMPH) * 60);
        return pickupTime.plusMinutes(minutes);
    }
}
