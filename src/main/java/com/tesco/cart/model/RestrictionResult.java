package com.tesco.cart.model;

public class RestrictionResult {

    private String ruleName;
    private RestrictionStatus status;

    public RestrictionResult(String ruleName, RestrictionStatus status) {
        this.ruleName = ruleName;
        this.status = status;
    }

    public String getRuleName() {
        return ruleName;
    }

    public RestrictionStatus getStatus() {
        return status;
    }
}
