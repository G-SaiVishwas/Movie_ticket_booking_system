package com.moviebooking.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateScreenRequest(
        @NotBlank String name,
        @NotNull @Min(1) Integer totalRows,
        @NotNull @Min(1) Integer totalColumns
) {
}
