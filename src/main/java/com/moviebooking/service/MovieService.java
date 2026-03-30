package com.moviebooking.service;

import com.moviebooking.dto.response.MovieShowResponse;
import java.util.List;

public interface MovieService {
    List<MovieShowResponse> getUpcomingShowsForMovieInCity(Long movieId, Long cityId);
}
