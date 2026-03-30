package com.moviebooking.service;

import com.moviebooking.dto.response.CityResponse;
import com.moviebooking.dto.response.MovieResponse;
import com.moviebooking.dto.response.TheaterResponse;
import java.util.List;

public interface CityService {
    List<CityResponse> getAllCities();

    List<MovieResponse> getMoviesByCity(Long cityId);

    List<TheaterResponse> getTheatersByCity(Long cityId);
}
