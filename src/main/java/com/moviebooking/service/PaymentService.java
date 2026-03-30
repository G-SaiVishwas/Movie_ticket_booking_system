package com.moviebooking.service;

import com.moviebooking.model.Booking;
import com.moviebooking.model.Payment;
import com.moviebooking.model.PaymentMethod;
import java.util.Optional;

public interface PaymentService {
    Payment processPayment(Booking booking, PaymentMethod method);

    void refundIfSuccessful(Booking booking);

    Optional<Payment> getPaymentForBooking(Long bookingId);
}
