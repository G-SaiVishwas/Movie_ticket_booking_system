package com.moviebooking.dto.request;

import com.moviebooking.model.PricingRuleType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record CreatePricingRuleRequest(
        @NotNull PricingRuleType ruleType,
        @NotNull @DecimalMin("0.0") BigDecimal multiplier,
        @NotBlank String parameters,
        Boolean active
) {
}
