package com.moviebooking.service.pricing;

import com.moviebooking.model.Show;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class OccupancyBasedPricingRule implements PricingRule {

    private final int minOccupancyPercent;
    private final BigDecimal multiplier;

    public OccupancyBasedPricingRule(int minOccupancyPercent, BigDecimal multiplier) {
        this.minOccupancyPercent = minOccupancyPercent;
        this.multiplier = multiplier;
    }

    public static OccupancyBasedPricingRule fromParameters(String parameters, BigDecimal multiplier, com.fasterxml.jackson.databind.ObjectMapper objectMapper) {
        try {
            com.fasterxml.jackson.databind.JsonNode root = objectMapper.readTree(parameters);
            int threshold = root.get("minOccupancyPercent").asInt();
            if (threshold < 0 || threshold > 100) {
                throw new IllegalArgumentException("minOccupancyPercent must be between 0 and 100");
            }
            return new OccupancyBasedPricingRule(threshold, multiplier);
        } catch (Exception exception) {
            throw new IllegalArgumentException("Invalid occupancy pricing parameters: " + parameters, exception);
        }
    }

    @Override
    public boolean applies(Show show, LocalDateTime showTime, int bookedSeatCount, int totalSeatCount) {
        if (totalSeatCount <= 0) {
            return false;
        }
        int occupancy = (int) Math.floor((bookedSeatCount * 100.0) / totalSeatCount);
        return occupancy >= minOccupancyPercent;
    }

    @Override
    public BigDecimal multiplier() {
        return multiplier;
    }
}
