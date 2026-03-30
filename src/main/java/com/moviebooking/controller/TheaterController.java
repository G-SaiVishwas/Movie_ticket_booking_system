package com.moviebooking.controller;

import com.moviebooking.dto.response.TheaterShowsByMovieResponse;
import com.moviebooking.service.TheaterService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/theaters")
public class TheaterController {

    private final TheaterService theaterService;

    public TheaterController(TheaterService theaterService) {
        this.theaterService = theaterService;
    }

    @GetMapping("/{theaterId}/shows")
    public ResponseEntity<List<TheaterShowsByMovieResponse>> getShowsByTheater(@PathVariable Long theaterId) {
        return ResponseEntity.ok(theaterService.getUpcomingShowsByTheaterGroupedByMovie(theaterId));
    }
}
