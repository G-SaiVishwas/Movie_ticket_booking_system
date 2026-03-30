package com.moviebooking.controller;

import com.moviebooking.dto.request.CreateMovieRequest;
import com.moviebooking.dto.request.CreatePricingRuleRequest;
import com.moviebooking.dto.request.CreateScreenRequest;
import com.moviebooking.dto.request.CreateShowRequest;
import com.moviebooking.dto.request.CreateTheaterRequest;
import com.moviebooking.dto.response.AdminShowResponse;
import com.moviebooking.dto.response.MovieResponse;
import com.moviebooking.dto.response.PricingRuleConfigResponse;
import com.moviebooking.dto.response.ScreenResponse;
import com.moviebooking.dto.response.TheaterResponse;
import com.moviebooking.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @PostMapping("/movies")
    public ResponseEntity<MovieResponse> addMovie(@Valid @RequestBody CreateMovieRequest request) {
        return ResponseEntity.status(201).body(adminService.addMovie(request));
    }

    @PostMapping("/theaters")
    public ResponseEntity<TheaterResponse> addTheater(@Valid @RequestBody CreateTheaterRequest request) {
        return ResponseEntity.status(201).body(adminService.addTheater(request));
    }

    @PostMapping("/theaters/{theaterId}/screens")
    public ResponseEntity<ScreenResponse> addScreen(
            @PathVariable Long theaterId,
            @Valid @RequestBody CreateScreenRequest request
    ) {
        return ResponseEntity.status(201).body(adminService.addScreen(theaterId, request));
    }

    @PostMapping("/shows")
    public ResponseEntity<AdminShowResponse> addShow(@Valid @RequestBody CreateShowRequest request) {
        return ResponseEntity.status(201).body(adminService.addShow(request));
    }

    @PostMapping("/pricing-rules")
    public ResponseEntity<PricingRuleConfigResponse> addPricingRule(@Valid @RequestBody CreatePricingRuleRequest request) {
        return ResponseEntity.status(201).body(adminService.addPricingRule(request));
    }
}
