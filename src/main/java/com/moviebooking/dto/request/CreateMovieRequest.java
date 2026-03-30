package com.moviebooking.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateMovieRequest(
        @NotBlank String title,
        @NotNull @Min(1) Integer durationMinutes,
        @NotBlank String language,
        @NotBlank String genre
) {
}
