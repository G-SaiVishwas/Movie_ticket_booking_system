package com.moviebooking.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record CreateBookingRequest(
        @NotBlank String userEmail,
        @NotNull Long showId,
        @NotEmpty List<Long> seatIds
) {
}
