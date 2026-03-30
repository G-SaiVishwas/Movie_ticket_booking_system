package com.moviebooking.dto.response;

import java.time.LocalDateTime;

public record ShowWithAvailabilityResponse(Long showId, String screenName, LocalDateTime startTime, long availableSeatCount) {
}
