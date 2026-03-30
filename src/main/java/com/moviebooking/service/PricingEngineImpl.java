package com.moviebooking.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.moviebooking.model.PricingRuleConfig;
import com.moviebooking.model.PricingRuleType;
import com.moviebooking.model.SeatCategory;
import com.moviebooking.model.Show;
import com.moviebooking.repository.PricingRuleConfigRepository;
import com.moviebooking.service.pricing.DayOfWeekPricingRule;
import com.moviebooking.service.pricing.OccupancyBasedPricingRule;
import com.moviebooking.service.pricing.PricingRule;
import com.moviebooking.service.pricing.WeekOfMonthPricingRule;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class PricingEngineImpl implements PricingEngine {

    private final PricingRuleConfigRepository pricingRuleConfigRepository;
    private final ObjectMapper objectMapper;

    public PricingEngineImpl(PricingRuleConfigRepository pricingRuleConfigRepository, ObjectMapper objectMapper) {
        this.pricingRuleConfigRepository = pricingRuleConfigRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public BigDecimal calculatePrice(Show show, SeatCategory seatCategory, int bookedSeatCount, int totalSeatCount) {
        BigDecimal basePrice = resolveBasePrice(show, seatCategory);
        BigDecimal computedPrice = basePrice;
        for (PricingRule pricingRule : loadRules()) {
            if (pricingRule.applies(show, show.getStartTime(), bookedSeatCount, totalSeatCount)) {
                computedPrice = computedPrice.multiply(pricingRule.multiplier());
            }
        }
        if (computedPrice.compareTo(basePrice) < 0) {
            computedPrice = basePrice;
        }
        return computedPrice.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal resolveBasePrice(Show show, SeatCategory seatCategory) {
        return switch (seatCategory) {
            case STANDARD -> show.getBasePriceStandard();
            case PREMIUM -> show.getBasePricePremium();
            case RECLINER -> show.getBasePriceRecliner();
        };
    }

    private List<PricingRule> loadRules() {
        List<PricingRuleConfig> configs = pricingRuleConfigRepository.findByActiveTrue();
        List<PricingRule> rules = new ArrayList<>();
        for (PricingRuleConfig config : configs) {
            rules.add(createRule(config));
        }
        return rules;
    }

    private PricingRule createRule(PricingRuleConfig config) {
        PricingRuleType type = config.getRuleType();
        return switch (type) {
            case DAY_OF_WEEK -> DayOfWeekPricingRule.fromParameters(config.getParameters(), config.getMultiplier(), objectMapper);
            case WEEK_OF_MONTH -> WeekOfMonthPricingRule.fromParameters(config.getParameters(), config.getMultiplier(), objectMapper);
            case OCCUPANCY_BASED -> OccupancyBasedPricingRule.fromParameters(config.getParameters(), config.getMultiplier(), objectMapper);
        };
    }
}
