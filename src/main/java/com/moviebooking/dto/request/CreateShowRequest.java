package com.moviebooking.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CreateShowRequest(
        @NotNull Long movieId,
        @NotNull Long screenId,
        @NotNull LocalDateTime startTime,
        @NotNull @DecimalMin("0.0") BigDecimal basePriceStandard,
        @NotNull @DecimalMin("0.0") BigDecimal basePricePremium,
        @NotNull @DecimalMin("0.0") BigDecimal basePriceRecliner
) {
}
