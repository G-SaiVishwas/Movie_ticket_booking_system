package com.moviebooking.service;

import com.moviebooking.exception.PaymentAlreadyProcessedException;
import com.moviebooking.model.Booking;
import com.moviebooking.model.Payment;
import com.moviebooking.model.PaymentMethod;
import com.moviebooking.model.PaymentStatus;
import com.moviebooking.repository.PaymentRepository;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;

    public PaymentServiceImpl(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    @Override
    @Transactional
    public Payment processPayment(Booking booking, PaymentMethod method) {
        Optional<Payment> existingPayment = paymentRepository.findByBookingId(booking.getId());
        if (existingPayment.isPresent()) {
            Payment payment = existingPayment.get();
            if (payment.getStatus() == PaymentStatus.SUCCESS || payment.getStatus() == PaymentStatus.REFUNDED) {
                throw new PaymentAlreadyProcessedException("Payment already processed for booking: " + booking.getId());
            }
        }

        Payment payment = existingPayment.orElseGet(Payment::new);
        payment.setBooking(booking);
        payment.setAmount(booking.getTotalAmount());
        payment.setMethod(method);
        payment.setStatus(PaymentStatus.SUCCESS);
        payment.setTransactionId("TXN-" + UUID.randomUUID());
        payment.setCreatedAt(LocalDateTime.now());
        return paymentRepository.save(payment);
    }

    @Override
    @Transactional
    public void refundIfSuccessful(Booking booking) {
        paymentRepository.findByBookingId(booking.getId()).ifPresent(payment -> {
            if (payment.getStatus() == PaymentStatus.SUCCESS) {
                payment.setStatus(PaymentStatus.REFUNDED);
                paymentRepository.save(payment);
            }
        });
    }

    @Override
    public Optional<Payment> getPaymentForBooking(Long bookingId) {
        return paymentRepository.findByBookingId(bookingId);
    }
}
