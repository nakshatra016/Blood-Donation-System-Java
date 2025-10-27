package com.bloodapp.strategy;

import com.bloodapp.model.Donor;
import com.bloodapp.util.GeoUtil;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class NearestMatchingStrategy implements MatchingStrategy {
    @Override
    public List<Donor> match(List<Donor> donors, double reqLat, double reqLon, String bloodType) {
        return donors.stream()
                .filter(Donor::isAvailable)
                .filter(d -> d.getBloodType().equalsIgnoreCase(bloodType))
                .sorted(Comparator.comparingDouble(d -> GeoUtil.distanceKm(reqLat, reqLon, d.getLatitude(), d.getLongitude())))
                .collect(Collectors.toList());
    }
}