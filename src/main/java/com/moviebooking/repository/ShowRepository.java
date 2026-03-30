package com.moviebooking.repository;

import com.moviebooking.model.Show;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShowRepository extends JpaRepository<Show, Long> {

    @EntityGraph(attributePaths = {"movie", "screen", "screen.theater"})
    List<Show> findByMovieIdAndScreenTheaterCityIdAndStartTimeAfterOrderByStartTimeAsc(
            Long movieId,
            Long cityId,
            LocalDateTime now
    );

    @EntityGraph(attributePaths = {"movie", "screen", "screen.theater"})
    List<Show> findByScreenTheaterIdAndStartTimeAfterOrderByStartTimeAsc(Long theaterId, LocalDateTime now);
}
