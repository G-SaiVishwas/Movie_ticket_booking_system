package com.moviebooking.service;

import com.moviebooking.dto.request.CreateBookingRequest;
import com.moviebooking.dto.request.PayBookingRequest;
import com.moviebooking.dto.response.BookingResponse;
import com.moviebooking.dto.response.BookingSeatResponse;
import com.moviebooking.exception.BookingNotFoundException;
import com.moviebooking.exception.PaymentAlreadyProcessedException;
import com.moviebooking.exception.ShowNotFoundException;
import com.moviebooking.exception.UserNotFoundException;
import com.moviebooking.model.Booking;
import com.moviebooking.model.BookingSeat;
import com.moviebooking.model.BookingStatus;
import com.moviebooking.model.Payment;
import com.moviebooking.model.Show;
import com.moviebooking.model.ShowSeat;
import com.moviebooking.model.ShowSeatStatus;
import com.moviebooking.model.User;
import com.moviebooking.repository.BookingRepository;
import com.moviebooking.repository.BookingSeatRepository;
import com.moviebooking.repository.ShowRepository;
import com.moviebooking.repository.ShowSeatRepository;
import com.moviebooking.repository.UserRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookingServiceImpl implements BookingService {

    private final UserRepository userRepository;
    private final ShowRepository showRepository;
    private final ShowSeatRepository showSeatRepository;
    private final BookingRepository bookingRepository;
    private final BookingSeatRepository bookingSeatRepository;
    private final SeatReservationService seatReservationService;
    private final PaymentService paymentService;

    public BookingServiceImpl(
            UserRepository userRepository,
            ShowRepository showRepository,
            ShowSeatRepository showSeatRepository,
            BookingRepository bookingRepository,
            BookingSeatRepository bookingSeatRepository,
            SeatReservationService seatReservationService,
            PaymentService paymentService
    ) {
        this.userRepository = userRepository;
        this.showRepository = showRepository;
        this.showSeatRepository = showSeatRepository;
        this.bookingRepository = bookingRepository;
        this.bookingSeatRepository = bookingSeatRepository;
        this.seatReservationService = seatReservationService;
        this.paymentService = paymentService;
    }

    @Override
    @Transactional
    public BookingResponse createBooking(CreateBookingRequest request) {
        User user = userRepository.findByEmail(request.userEmail())
                .orElseThrow(() -> new UserNotFoundException("User not found: " + request.userEmail()));
        Show show = showRepository.findById(request.showId())
                .orElseThrow(() -> new ShowNotFoundException("Show not found: " + request.showId()));
        Booking booking = seatReservationService.createPendingBooking(user, show, request.seatIds());
        return toBookingResponse(booking);
    }

    @Override
    @Transactional
    public BookingResponse payBooking(Long bookingId, PayBookingRequest request) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException("Booking not found: " + bookingId));

        if (booking.getStatus() == BookingStatus.CONFIRMED) {
            throw new PaymentAlreadyProcessedException("Booking is already confirmed: " + bookingId);
        }
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new IllegalArgumentException("Cancelled booking cannot be paid: " + bookingId);
        }

        List<BookingSeat> bookingSeats = bookingSeatRepository.findByBookingId(bookingId);
        for (BookingSeat bookingSeat : bookingSeats) {
            ShowSeat showSeat = bookingSeat.getShowSeat();
            if (showSeat.getStatus() != ShowSeatStatus.TEMPORARILY_RESERVED) {
                throw new IllegalStateException("Seat is no longer reserved for payment: " + showSeat.getId());
            }
            showSeat.setStatus(ShowSeatStatus.BOOKED);
            showSeat.setReservedByUserId(null);
            showSeat.setReservedUntil(null);
            showSeatRepository.save(showSeat);
        }

        booking.setStatus(BookingStatus.CONFIRMED);
        Booking savedBooking = bookingRepository.save(booking);
        paymentService.processPayment(savedBooking, request.paymentMethod());
        return toBookingResponse(savedBooking);
    }

    @Override
    @Transactional
    public BookingResponse cancelBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException("Booking not found: " + bookingId));

        if (booking.getStatus() != BookingStatus.CANCELLED) {
            seatReservationService.releaseSeatsForBooking(booking);
            booking.setStatus(BookingStatus.CANCELLED);
            bookingRepository.save(booking);
            paymentService.refundIfSuccessful(booking);
        }

        return toBookingResponse(booking);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingResponse> getBookingHistory(String userEmail) {
        if (userRepository.findByEmail(userEmail).isEmpty()) {
            throw new UserNotFoundException("User not found: " + userEmail);
        }
        return bookingRepository.findByUserEmailOrderByCreatedAtDesc(userEmail).stream()
                .map(this::toBookingResponse)
                .toList();
    }

    private BookingResponse toBookingResponse(Booking booking) {
        List<BookingSeatResponse> seatResponses = bookingSeatRepository.findByBookingId(booking.getId()).stream()
                .map(bookingSeat -> new BookingSeatResponse(
                        bookingSeat.getShowSeat().getId(),
                        bookingSeat.getShowSeat().getSeat().getId(),
                        bookingSeat.getShowSeat().getSeat().getRowLabel(),
                        bookingSeat.getShowSeat().getSeat().getColumnNumber(),
                        bookingSeat.getShowSeat().getSeat().getCategory(),
                        bookingSeat.getShowSeat().getFinalPrice(),
                        bookingSeat.getShowSeat().getStatus()
                ))
                .toList();

        Optional<Payment> payment = paymentService.getPaymentForBooking(booking.getId());

        return new BookingResponse(
                booking.getId(),
                booking.getStatus(),
                booking.getTotalAmount(),
                booking.getCreatedAt(),
                booking.getUser().getEmail(),
                booking.getShow().getId(),
                booking.getShow().getMovie().getTitle(),
                booking.getShow().getScreen().getTheater().getName(),
                booking.getShow().getScreen().getName(),
                booking.getShow().getStartTime(),
                seatResponses,
                payment.map(Payment::getStatus).orElse(null),
                payment.map(Payment::getTransactionId).orElse(null)
        );
    }
}
