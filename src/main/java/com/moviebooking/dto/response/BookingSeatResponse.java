package com.moviebooking.dto.response;

import com.moviebooking.model.SeatCategory;
import com.moviebooking.model.ShowSeatStatus;
import java.math.BigDecimal;

public record BookingSeatResponse(
        Long showSeatId,
        Long seatId,
        String rowLabel,
        Integer columnNumber,
        SeatCategory category,
        BigDecimal price,
        ShowSeatStatus status
) {
}
