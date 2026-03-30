package com.moviebooking.controller;

import com.moviebooking.dto.response.CityResponse;
import com.moviebooking.dto.response.MovieResponse;
import com.moviebooking.dto.response.TheaterResponse;
import com.moviebooking.service.CityService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cities")
public class CityController {

    private final CityService cityService;

    public CityController(CityService cityService) {
        this.cityService = cityService;
    }

    @GetMapping
    public ResponseEntity<List<CityResponse>> getCities() {
        return ResponseEntity.ok(cityService.getAllCities());
    }

    @GetMapping("/{cityId}/movies")
    public ResponseEntity<List<MovieResponse>> getMoviesByCity(@PathVariable Long cityId) {
        return ResponseEntity.ok(cityService.getMoviesByCity(cityId));
    }

    @GetMapping("/{cityId}/theaters")
    public ResponseEntity<List<TheaterResponse>> getTheatersByCity(@PathVariable Long cityId) {
        return ResponseEntity.ok(cityService.getTheatersByCity(cityId));
    }
}
