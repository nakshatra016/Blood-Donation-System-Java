package com.bloodapp.strategy;

import com.bloodapp.model.Donor;

import java.util.List;

public interface MatchingStrategy {
    /**
     * Return an ordered list of donors best matching criteria
     */
    List<Donor> match(List<Donor> donors, double reqLat, double reqLon, String bloodType);
}