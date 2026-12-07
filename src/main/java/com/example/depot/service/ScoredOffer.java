package com.example.depot.service;

import com.example.depot.model.Offer;

/** An eligible offer together with its distance and score breakdown (all scores in [0..1]). */
public record ScoredOffer(
        Offer offer,
        double distanceKm,
        double areaScore,
        double proximityScore,
        double priceScore,
        double totalScore) {

    public int totalPercent() {
        return (int) Math.round(totalScore * 100);
    }
}
