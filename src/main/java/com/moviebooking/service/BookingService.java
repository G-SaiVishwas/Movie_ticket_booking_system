package com.moviebooking.service;

import com.moviebooking.dto.request.CreateBookingRequest;
import com.moviebooking.dto.request.PayBookingRequest;
import com.moviebooking.dto.response.BookingResponse;
import java.util.List;

public interface BookingService {
    BookingResponse createBooking(CreateBookingRequest request);

    BookingResponse payBooking(Long bookingId, PayBookingRequest request);

    BookingResponse cancelBooking(Long bookingId);

    List<BookingResponse> getBookingHistory(String userEmail);
}
