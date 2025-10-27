package com.bloodapp.strategy;

import com.bloodapp.model.Donor;

import java.util.List;

public class MatchingContext {
    private MatchingStrategy strategy;

    public MatchingContext(MatchingStrategy strategy) {
        this.strategy = strategy;
    }

    public void setStrategy(MatchingStrategy strategy) {
        this.strategy = strategy;
    }

    public List<Donor> match(List<Donor> donors, double lat, double lon, String bloodType) {
        return strategy.match(donors, lat, lon, bloodType);
    }
}