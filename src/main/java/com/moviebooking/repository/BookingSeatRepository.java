package com.moviebooking.repository;

import com.moviebooking.model.BookingSeat;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingSeatRepository extends JpaRepository<BookingSeat, Long> {

    @EntityGraph(attributePaths = {"showSeat", "showSeat.seat", "showSeat.show", "showSeat.show.movie", "showSeat.show.screen", "showSeat.show.screen.theater"})
    List<BookingSeat> findByBookingId(Long bookingId);

    @EntityGraph(attributePaths = {"booking"})
    List<BookingSeat> findByShowSeatIdIn(List<Long> showSeatIds);
}
