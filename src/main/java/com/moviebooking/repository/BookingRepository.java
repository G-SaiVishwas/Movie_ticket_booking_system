package com.moviebooking.repository;

import com.moviebooking.model.Booking;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    @EntityGraph(attributePaths = {"show", "show.movie", "show.screen", "show.screen.theater", "user"})
    List<Booking> findByUserEmailOrderByCreatedAtDesc(String email);
}
