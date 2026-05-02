package com.tesco.cart.model;

import java.util.List;

public class CartRestrictionResponse {

    private RestrictionStatus overallStatus;
    private List<RestrictionResult> results;

    public CartRestrictionResponse(RestrictionStatus overallStatus, List<RestrictionResult> results) {
        this.overallStatus = overallStatus;
        this.results = results;
    }

    public RestrictionStatus getOverallStatus() {
        return overallStatus;
    }

    public List<RestrictionResult> getResults() {
        return results;
    }
}
