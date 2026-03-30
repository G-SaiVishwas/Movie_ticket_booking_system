package com.moviebooking.service;

import com.moviebooking.model.Booking;
import com.moviebooking.model.Show;
import com.moviebooking.model.User;
import java.util.List;

public interface SeatReservationService {
    Booking createPendingBooking(User user, Show show, List<Long> showSeatIds);

    void releaseSeatsForBooking(Booking booking);

    void releaseExpiredReservations();
}
