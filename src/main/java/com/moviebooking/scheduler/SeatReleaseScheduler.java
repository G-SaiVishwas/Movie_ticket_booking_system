package com.moviebooking.scheduler;

import com.moviebooking.service.SeatReservationService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class SeatReleaseScheduler {

    private final SeatReservationService seatReservationService;

    public SeatReleaseScheduler(SeatReservationService seatReservationService) {
        this.seatReservationService = seatReservationService;
    }

    @Scheduled(fixedDelay = 60000)
    public void releaseExpiredTemporaryReservations() {
        seatReservationService.releaseExpiredReservations();
    }
}
