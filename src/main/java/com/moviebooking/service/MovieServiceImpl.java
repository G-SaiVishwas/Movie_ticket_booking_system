package com.moviebooking.service;

import com.moviebooking.dto.response.MovieShowResponse;
import com.moviebooking.model.Show;
import com.moviebooking.model.ShowSeatStatus;
import com.moviebooking.repository.ShowRepository;
import com.moviebooking.repository.ShowSeatRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class MovieServiceImpl implements MovieService {

    private final ShowRepository showRepository;
    private final ShowSeatRepository showSeatRepository;

    public MovieServiceImpl(ShowRepository showRepository, ShowSeatRepository showSeatRepository) {
        this.showRepository = showRepository;
        this.showSeatRepository = showSeatRepository;
    }

    @Override
    public List<MovieShowResponse> getUpcomingShowsForMovieInCity(Long movieId, Long cityId) {
        List<Show> shows = showRepository
                .findByMovieIdAndScreenTheaterCityIdAndStartTimeAfterOrderByStartTimeAsc(movieId, cityId, LocalDateTime.now());
        return shows.stream().map(show -> new MovieShowResponse(
                show.getId(),
                show.getScreen().getTheater().getName(),
                show.getScreen().getName(),
                show.getStartTime(),
                showSeatRepository.countByShowIdAndStatus(show.getId(), ShowSeatStatus.AVAILABLE)
        )).toList();
    }
}
