package com.moviebooking.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AdminShowResponse(
        Long showId,
        Long movieId,
        Long screenId,
        LocalDateTime startTime,
        BigDecimal basePriceStandard,
        BigDecimal basePricePremium,
        BigDecimal basePriceRecliner
) {
}
