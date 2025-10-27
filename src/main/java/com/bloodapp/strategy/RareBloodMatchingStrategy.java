package com.bloodapp.strategy;

import com.bloodapp.model.Donor;
import com.bloodapp.util.GeoUtil;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Prioritizes rare blood types (example: O-, AB-) first, then proximity.
 */
public class RareBloodMatchingStrategy implements MatchingStrategy {

    private static final Set<String> RARE = new HashSet<>(Arrays.asList("O-", "AB-"));

    @Override
    public List<Donor> match(List<Donor> donors, double reqLat, double reqLon, String bloodType) {
        // donors matching blood type
        List<Donor> filtered = donors.stream()
                .filter(Donor::isAvailable)
                .filter(d -> d.getBloodType().equalsIgnoreCase(bloodType))
                .collect(Collectors.toList());

        Comparator<Donor> comparator = Comparator.comparingInt((Donor d) -> RARE.contains(d.getBloodType()) ? 0 : 1)
                .thenComparingDouble(d -> GeoUtil.distanceKm(reqLat, reqLon, d.getLatitude(), d.getLongitude()));
        return filtered.stream().sorted(comparator).collect(Collectors.toList());
    }
}