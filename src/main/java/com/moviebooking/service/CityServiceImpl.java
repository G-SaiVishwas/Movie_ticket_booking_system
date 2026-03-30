package com.moviebooking.service;

import com.moviebooking.dto.response.CityResponse;
import com.moviebooking.dto.response.MovieResponse;
import com.moviebooking.dto.response.TheaterResponse;
import com.moviebooking.exception.ResourceNotFoundException;
import com.moviebooking.model.City;
import com.moviebooking.repository.CityRepository;
import com.moviebooking.repository.MovieRepository;
import com.moviebooking.repository.TheaterRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CityServiceImpl implements CityService {

    private final CityRepository cityRepository;
    private final MovieRepository movieRepository;
    private final TheaterRepository theaterRepository;

    public CityServiceImpl(CityRepository cityRepository, MovieRepository movieRepository, TheaterRepository theaterRepository) {
        this.cityRepository = cityRepository;
        this.movieRepository = movieRepository;
        this.theaterRepository = theaterRepository;
    }

    @Override
    public List<CityResponse> getAllCities() {
        return cityRepository.findAll().stream()
                .map(city -> new CityResponse(city.getId(), city.getName()))
                .toList();
    }

    @Override
    public List<MovieResponse> getMoviesByCity(Long cityId) {
        ensureCityExists(cityId);
        return movieRepository.findDistinctMoviesByCity(cityId, LocalDateTime.now()).stream()
                .map(movie -> new MovieResponse(
                        movie.getId(),
                        movie.getTitle(),
                        movie.getDurationMinutes(),
                        movie.getLanguage(),
                        movie.getGenre()
                ))
                .toList();
    }

    @Override
    public List<TheaterResponse> getTheatersByCity(Long cityId) {
        City city = ensureCityExists(cityId);
        return theaterRepository.findByCityIdOrderByName(cityId).stream()
                .map(theater -> new TheaterResponse(
                        theater.getId(),
                        theater.getName(),
                        theater.getAddress(),
                        city.getId(),
                        city.getName()
                ))
                .toList();
    }

    private City ensureCityExists(Long cityId) {
        return cityRepository.findById(cityId)
                .orElseThrow(() -> new ResourceNotFoundException("City not found: " + cityId));
    }
}
