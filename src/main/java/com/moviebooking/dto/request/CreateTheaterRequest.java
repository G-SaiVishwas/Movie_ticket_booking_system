package com.moviebooking.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateTheaterRequest(
        @NotBlank String name,
        @NotBlank String address,
        @NotNull Long cityId
) {
}
