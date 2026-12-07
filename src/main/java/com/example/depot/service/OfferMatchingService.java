package com.example.depot.service;

import com.example.depot.dao.OfferDao;
import com.example.depot.model.Need;
import com.example.depot.model.Offer;
import com.example.depot.util.GeoUtil;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Two-phase matching:
 *  1) eligibility  : OfferDao.searchOffers (type, area, price, dates) + within the seeker's max distance
 *  2) ranking      : score = 40% area + 40% proximity (Haversine) + 20% price
 */
@ApplicationScoped
public class OfferMatchingService {

    static final double W_AREA = 0.40;
    static final double W_PROXIMITY = 0.40;
    static final double W_PRICE = 0.20;

    @Inject OfferDao offerDao;

    public List<ScoredOffer> match(Need need) {
        // ---- Phase 1: eligible offers ----
        List<Offer> eligible = offerDao.searchOffers(
                need.getRequiredAreaSqm(),
                need.getNeedSpaceType(),
                need.getNeedStartDate(),
                need.getNeedEndDate(),
                need.getMaximumDailyBudget()
        );

        // ---- Phase 2: score + sort ----
        List<ScoredOffer> result = new ArrayList<>();
        for (Offer o : eligible) {
            double distance = GeoUtil.haversineKm(
                    need.getNeedLatitude(), need.getNeedLongitude(),
                    o.getOfferLatitude(), o.getOfferLongitude()
            );

            // Too far for this seeker: not eligible
            if (distance > need.getMaximumDistanceKm()) continue;

            double area = areaScore(need.getRequiredAreaSqm(), o.getAvailableAreaSqm());
            double proximity = proximityScore(distance, need.getMaximumDistanceKm());
            double price = priceScore(o.getOfferDailyPrice(), need.getMaximumDailyBudget());
            double total = W_AREA * area + W_PROXIMITY * proximity + W_PRICE * price;

            result.add(new ScoredOffer(o, distance, area, proximity, price, total));
        }

        result.sort(Comparator.comparingDouble(ScoredOffer::totalScore).reversed()
                .thenComparingDouble(ScoredOffer::distanceKm));
        return result;
    }

    /** 1.0 when the offered area equals the needed area, decreasing as the space gets oversized. */
    static double areaScore(double required, double available) {
        if (available <= 0) return 0;
        return clamp(required / available);
    }

    /** 1.0 at distance 0, 0.0 at the seeker's maximum distance. */
    static double proximityScore(double distanceKm, double maxDistanceKm) {
        if (maxDistanceKm <= 0) return 0;
        return clamp(1 - distanceKm / maxDistanceKm);
    }

    /** 1.0 for a free offer, 0.0 for an offer costing the whole budget: the cheaper the better. */
    static double priceScore(double dailyPrice, double maxBudget) {
        if (maxBudget <= 0) return 0;
        return clamp(1 - dailyPrice / maxBudget);
    }

    private static double clamp(double v) {
        return Math.max(0, Math.min(1, v));
    }
}
