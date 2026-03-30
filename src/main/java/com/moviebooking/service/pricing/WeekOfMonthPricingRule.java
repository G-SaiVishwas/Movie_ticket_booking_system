package com.moviebooking.service.pricing;

import com.moviebooking.model.Show;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.WeekFields;
import java.util.Locale;

public class WeekOfMonthPricingRule implements PricingRule {

    private final int weekOfMonth;
    private final BigDecimal multiplier;

    public WeekOfMonthPricingRule(int weekOfMonth, BigDecimal multiplier) {
        this.weekOfMonth = weekOfMonth;
        this.multiplier = multiplier;
    }

    public static WeekOfMonthPricingRule fromParameters(String parameters, BigDecimal multiplier, com.fasterxml.jackson.databind.ObjectMapper objectMapper) {
        try {
            com.fasterxml.jackson.databind.JsonNode root = objectMapper.readTree(parameters);
            int week = root.get("weekOfMonth").asInt();
            if (week < 1 || week > 5) {
                throw new IllegalArgumentException("weekOfMonth must be between 1 and 5");
            }
            return new WeekOfMonthPricingRule(week, multiplier);
        } catch (Exception exception) {
            throw new IllegalArgumentException("Invalid week-of-month pricing parameters: " + parameters, exception);
        }
    }

    @Override
    public boolean applies(Show show, LocalDateTime showTime, int bookedSeatCount, int totalSeatCount) {
        int week = showTime.get(WeekFields.of(Locale.getDefault()).weekOfMonth());
        return week == weekOfMonth;
    }

    @Override
    public BigDecimal multiplier() {
        return multiplier;
    }
}
