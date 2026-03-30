package com.moviebooking.dto.response;

import com.moviebooking.model.BookingStatus;
import com.moviebooking.model.PaymentStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record BookingResponse(
        Long bookingId,
        BookingStatus status,
        BigDecimal totalAmount,
        LocalDateTime createdAt,
        String userEmail,
        Long showId,
        String movieTitle,
        String theaterName,
        String screenName,
        LocalDateTime startTime,
        List<BookingSeatResponse> seats,
        PaymentStatus paymentStatus,
        String transactionId
) {
}
