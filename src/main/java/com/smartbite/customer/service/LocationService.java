package com.smartbite.customer.service;

import org.springframework.stereotype.Service;

@Service
public class LocationService {

    // Default restaurant reference location (e.g. Colombo, Sri Lanka)
    private static final double DEFAULT_LAT = 6.9271;
    private static final double DEFAULT_LNG = 79.8612;

    public double getDefaultLatitude() { return DEFAULT_LAT; }
    public double getDefaultLongitude() { return DEFAULT_LNG; }

    public double calculateDistanceKm(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371; // Earth radius in km
        double latDist = Math.toRadians(lat2 - lat1);
        double lonDist = Math.toRadians(lon2 - lon1);
        double a = Math.sin(latDist / 2) * Math.sin(latDist / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDist / 2) * Math.sin(lonDist / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }
}
