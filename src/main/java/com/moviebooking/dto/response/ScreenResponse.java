package com.moviebooking.dto.response;

public record ScreenResponse(
        Long id,
        String name,
        Long theaterId,
        Integer totalRows,
        Integer totalColumns,
        Integer totalSeats
) {
}
