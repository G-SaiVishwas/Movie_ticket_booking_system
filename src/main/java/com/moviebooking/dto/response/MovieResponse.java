package com.moviebooking.dto.response;

public record MovieResponse(Long id, String title, Integer durationMinutes, String language, String genre) {
}
