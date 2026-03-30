package com.moviebooking.repository;

import com.moviebooking.model.ShowSeat;
import com.moviebooking.model.ShowSeatStatus;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ShowSeatRepository extends JpaRepository<ShowSeat, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select ss from ShowSeat ss
            where ss.show.id = :showId and ss.id in :showSeatIds
            """)
    List<ShowSeat> lockByShowIdAndShowSeatIds(@Param("showId") Long showId, @Param("showSeatIds") List<Long> showSeatIds);

    @EntityGraph(attributePaths = {"seat", "show", "show.movie", "show.screen", "show.screen.theater"})
    List<ShowSeat> findByShowIdOrderBySeatRowLabelAscSeatColumnNumberAsc(Long showId);

    long countByShowId(Long showId);

    long countByShowIdAndStatus(Long showId, ShowSeatStatus status);

    long countByShowIdAndStatusIn(Long showId, List<ShowSeatStatus> statuses);

    List<ShowSeat> findByStatusAndReservedUntilBefore(ShowSeatStatus status, LocalDateTime time);
}
