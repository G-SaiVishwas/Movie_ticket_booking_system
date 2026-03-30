package com.moviebooking.dto.response;

import java.time.LocalDateTime;

public record MovieShowResponse(
        Long showId,
        String theaterName,
        String screenName,
        LocalDateTime startTime,
        long availableSeatCount
) {
}
