package com.moviebooking.service;

import com.moviebooking.dto.response.TheaterShowsByMovieResponse;
import java.util.List;

public interface TheaterService {
    List<TheaterShowsByMovieResponse> getUpcomingShowsByTheaterGroupedByMovie(Long theaterId);
}
