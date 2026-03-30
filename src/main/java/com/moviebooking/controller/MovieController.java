package com.moviebooking.controller;

import com.moviebooking.dto.response.MovieShowResponse;
import com.moviebooking.service.MovieService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/movies")
public class MovieController {

    private final MovieService movieService;

    public MovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    @GetMapping("/{movieId}/shows")
    public ResponseEntity<List<MovieShowResponse>> getShowsForMovie(
            @PathVariable Long movieId,
            @RequestParam Long cityId
    ) {
        return ResponseEntity.ok(movieService.getUpcomingShowsForMovieInCity(movieId, cityId));
    }
}
