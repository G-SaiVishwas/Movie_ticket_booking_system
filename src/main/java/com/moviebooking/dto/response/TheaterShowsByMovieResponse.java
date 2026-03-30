package com.moviebooking.dto.response;

import java.util.List;

public record TheaterShowsByMovieResponse(Long movieId, String movieTitle, List<ShowWithAvailabilityResponse> shows) {
}
