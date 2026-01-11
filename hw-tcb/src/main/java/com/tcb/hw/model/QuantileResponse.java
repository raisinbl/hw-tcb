package com.tcb.hw.model;

public class QuantileResponse {
    double calculatedQuantile;
    long totalElement;

    public QuantileResponse(long totalElement, double calculatedQuantile) {
        this.totalElement = totalElement;
        this.calculatedQuantile = calculatedQuantile;
    }

    public long getTotalElement() {
        return totalElement;
    }

    public double getCalculatedQuantile() {
        return calculatedQuantile;
    }
}
