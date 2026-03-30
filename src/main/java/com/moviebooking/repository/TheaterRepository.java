package com.moviebooking.repository;

import com.moviebooking.model.Theater;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TheaterRepository extends JpaRepository<Theater, Long> {
    List<Theater> findByCityIdOrderByName(Long cityId);
}
