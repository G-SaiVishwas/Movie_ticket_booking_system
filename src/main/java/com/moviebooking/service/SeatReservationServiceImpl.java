package com.moviebooking.service;

import com.moviebooking.exception.SeatNotAvailableException;
import com.moviebooking.model.Booking;
import com.moviebooking.model.BookingSeat;
import com.moviebooking.model.BookingStatus;
import com.moviebooking.model.Show;
import com.moviebooking.model.ShowSeat;
import com.moviebooking.model.ShowSeatStatus;
import com.moviebooking.model.User;
import com.moviebooking.repository.BookingRepository;
import com.moviebooking.repository.BookingSeatRepository;
import com.moviebooking.repository.ShowSeatRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SeatReservationServiceImpl implements SeatReservationService {

    private static final long TEMP_RESERVATION_MINUTES = 10;

    private final ShowSeatRepository showSeatRepository;
    private final BookingRepository bookingRepository;
    private final BookingSeatRepository bookingSeatRepository;
    private final PricingEngine pricingEngine;

    public SeatReservationServiceImpl(
            ShowSeatRepository showSeatRepository,
            BookingRepository bookingRepository,
            BookingSeatRepository bookingSeatRepository,
            PricingEngine pricingEngine
    ) {
        this.showSeatRepository = showSeatRepository;
        this.bookingRepository = bookingRepository;
        this.bookingSeatRepository = bookingSeatRepository;
        this.pricingEngine = pricingEngine;
    }

    @Override
    @Transactional
    public Booking createPendingBooking(User user, Show show, List<Long> showSeatIds) {
        List<ShowSeat> lockedShowSeats = showSeatRepository.lockByShowIdAndShowSeatIds(show.getId(), showSeatIds);
        if (lockedShowSeats.size() != showSeatIds.size()) {
            throw new SeatNotAvailableException("One or more selected seats are unavailable");
        }

        for (ShowSeat showSeat : lockedShowSeats) {
            if (showSeat.getStatus() != ShowSeatStatus.AVAILABLE) {
                throw new SeatNotAvailableException("One or more selected seats are unavailable");
            }
        }

        int bookedSeatCount = (int) showSeatRepository.countByShowIdAndStatus(show.getId(), ShowSeatStatus.BOOKED);
        int totalSeatCount = (int) showSeatRepository.countByShowId(show.getId());

        LocalDateTime reservedUntil = LocalDateTime.now().plusMinutes(TEMP_RESERVATION_MINUTES);
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (ShowSeat showSeat : lockedShowSeats) {
            showSeat.setStatus(ShowSeatStatus.TEMPORARILY_RESERVED);
            showSeat.setReservedByUserId(user.getId());
            showSeat.setReservedUntil(reservedUntil);
            BigDecimal finalPrice = pricingEngine.calculatePrice(
                    show,
                    showSeat.getSeat().getCategory(),
                    bookedSeatCount,
                    totalSeatCount
            );
            showSeat.setFinalPrice(finalPrice);
            totalAmount = totalAmount.add(finalPrice);
        }

        showSeatRepository.saveAll(lockedShowSeats);

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setShow(show);
        booking.setStatus(BookingStatus.PENDING_PAYMENT);
        booking.setTotalAmount(totalAmount);
        booking.setCreatedAt(LocalDateTime.now());
        Booking savedBooking = bookingRepository.save(booking);

        List<BookingSeat> bookingSeats = new ArrayList<>();
        for (ShowSeat showSeat : lockedShowSeats) {
            BookingSeat bookingSeat = new BookingSeat();
            bookingSeat.setBooking(savedBooking);
            bookingSeat.setShowSeat(showSeat);
            bookingSeats.add(bookingSeat);
        }

        bookingSeatRepository.saveAll(bookingSeats);
        return savedBooking;
    }

    @Override
    @Transactional
    public void releaseSeatsForBooking(Booking booking) {
        List<BookingSeat> bookingSeats = bookingSeatRepository.findByBookingId(booking.getId());
        List<ShowSeat> showSeats = bookingSeats.stream().map(BookingSeat::getShowSeat).toList();
        for (ShowSeat showSeat : showSeats) {
            showSeat.setStatus(ShowSeatStatus.AVAILABLE);
            showSeat.setReservedByUserId(null);
            showSeat.setReservedUntil(null);
            showSeat.setFinalPrice(null);
        }
        showSeatRepository.saveAll(showSeats);
    }

    @Override
    @Transactional
    public void releaseExpiredReservations() {
        List<ShowSeat> expiredSeats = showSeatRepository.findByStatusAndReservedUntilBefore(
                ShowSeatStatus.TEMPORARILY_RESERVED,
                LocalDateTime.now()
        );
        if (expiredSeats.isEmpty()) {
            return;
        }

        List<Long> showSeatIds = expiredSeats.stream().map(ShowSeat::getId).toList();
        List<BookingSeat> bookingSeats = bookingSeatRepository.findByShowSeatIdIn(showSeatIds);
        Map<Long, Booking> bookingsToCancel = new HashMap<>();

        for (BookingSeat bookingSeat : bookingSeats) {
            Booking booking = bookingSeat.getBooking();
            if (booking.getStatus() == BookingStatus.PENDING_PAYMENT) {
                booking.setStatus(BookingStatus.CANCELLED);
                bookingsToCancel.put(booking.getId(), booking);
            }
        }

        for (ShowSeat showSeat : expiredSeats) {
            showSeat.setStatus(ShowSeatStatus.AVAILABLE);
            showSeat.setReservedByUserId(null);
            showSeat.setReservedUntil(null);
            showSeat.setFinalPrice(null);
        }

        bookingRepository.saveAll(bookingsToCancel.values());
        showSeatRepository.saveAll(expiredSeats);
    }
}
