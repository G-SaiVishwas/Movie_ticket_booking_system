package com.moviebooking.service.pricing;

import com.moviebooking.model.Show;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

public class DayOfWeekPricingRule implements PricingRule {

    private final Set<DayOfWeek> allowedDays;
    private final BigDecimal multiplier;

    public DayOfWeekPricingRule(Set<DayOfWeek> allowedDays, BigDecimal multiplier) {
        this.allowedDays = allowedDays;
        this.multiplier = multiplier;
    }

    public static DayOfWeekPricingRule fromParameters(String parameters, BigDecimal multiplier, com.fasterxml.jackson.databind.ObjectMapper objectMapper) {
        try {
            Set<DayOfWeek> days = new HashSet<>();
            com.fasterxml.jackson.databind.JsonNode root = objectMapper.readTree(parameters);
            if (root.hasNonNull("dayOfWeek")) {
                days.add(DayOfWeek.valueOf(root.get("dayOfWeek").asText()));
            }
            if (root.has("daysOfWeek") && root.get("daysOfWeek").isArray()) {
                Iterator<com.fasterxml.jackson.databind.JsonNode> iterator = root.get("daysOfWeek").elements();
                while (iterator.hasNext()) {
                    days.add(DayOfWeek.valueOf(iterator.next().asText()));
                }
            }
            if (days.isEmpty()) {
                throw new IllegalArgumentException("Missing dayOfWeek or daysOfWeek");
            }
            return new DayOfWeekPricingRule(days, multiplier);
        } catch (Exception exception) {
            throw new IllegalArgumentException("Invalid day-of-week pricing parameters: " + parameters, exception);
        }
    }

    @Override
    public boolean applies(Show show, LocalDateTime showTime, int bookedSeatCount, int totalSeatCount) {
        return allowedDays.contains(showTime.getDayOfWeek());
    }

    @Override
    public BigDecimal multiplier() {
        return multiplier;
    }
}
