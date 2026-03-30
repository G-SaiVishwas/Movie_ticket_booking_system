package com.moviebooking.repository;

import com.moviebooking.model.Movie;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MovieRepository extends JpaRepository<Movie, Long> {

    @Query("""
        select distinct m from Show s
        join s.movie m
        join s.screen sc
        join sc.theater t
        where t.city.id = :cityId and s.startTime >= :now
        order by m.title
        """)
    List<Movie> findDistinctMoviesByCity(@Param("cityId") Long cityId, @Param("now") LocalDateTime now);
}
