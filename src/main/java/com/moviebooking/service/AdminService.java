package com.moviebooking.service;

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

public interface AdminService {
    MovieResponse addMovie(CreateMovieRequest request);

    TheaterResponse addTheater(CreateTheaterRequest request);

    ScreenResponse addScreen(Long theaterId, CreateScreenRequest request);

    AdminShowResponse addShow(CreateShowRequest request);

    PricingRuleConfigResponse addPricingRule(CreatePricingRuleRequest request);
}
