package com.moviebooking.service;

import com.moviebooking.dto.response.ShowWithAvailabilityResponse;
import com.moviebooking.dto.response.TheaterShowsByMovieResponse;
import com.moviebooking.model.Show;
import com.moviebooking.model.ShowSeatStatus;
import com.moviebooking.repository.ShowRepository;
import com.moviebooking.repository.ShowSeatRepository;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class TheaterServiceImpl implements TheaterService {

    private final ShowRepository showRepository;
    private final ShowSeatRepository showSeatRepository;

    public TheaterServiceImpl(ShowRepository showRepository, ShowSeatRepository showSeatRepository) {
        this.showRepository = showRepository;
        this.showSeatRepository = showSeatRepository;
    }

    @Override
    public List<TheaterShowsByMovieResponse> getUpcomingShowsByTheaterGroupedByMovie(Long theaterId) {
        List<Show> shows = showRepository.findByScreenTheaterIdAndStartTimeAfterOrderByStartTimeAsc(theaterId, LocalDateTime.now());
        Map<Long, TheaterShowsByMovieResponse> grouped = new LinkedHashMap<>();
        for (Show show : shows) {
            long availableSeats = showSeatRepository.countByShowIdAndStatus(show.getId(), ShowSeatStatus.AVAILABLE);
            ShowWithAvailabilityResponse showResponse = new ShowWithAvailabilityResponse(
                    show.getId(),
                    show.getScreen().getName(),
                    show.getStartTime(),
                    availableSeats
            );
            TheaterShowsByMovieResponse existing = grouped.get(show.getMovie().getId());
            if (existing == null) {
                grouped.put(show.getMovie().getId(), new TheaterShowsByMovieResponse(
                        show.getMovie().getId(),
                        show.getMovie().getTitle(),
                        new java.util.ArrayList<>(List.of(showResponse))
                ));
            } else {
                ((java.util.ArrayList<ShowWithAvailabilityResponse>) existing.shows()).add(showResponse);
            }
        }
        return List.copyOf(grouped.values());
    }
}
