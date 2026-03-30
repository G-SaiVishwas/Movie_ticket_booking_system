package com.moviebooking.dto.response;

import com.moviebooking.model.PricingRuleType;
import java.math.BigDecimal;

public record PricingRuleConfigResponse(Long id, PricingRuleType ruleType, BigDecimal multiplier, String parameters, boolean active) {
}
