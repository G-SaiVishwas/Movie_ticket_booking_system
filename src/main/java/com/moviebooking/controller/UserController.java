package com.moviebooking.controller;

import com.moviebooking.dto.request.CreateUserRequest;
import com.moviebooking.dto.response.BookingResponse;
import com.moviebooking.dto.response.UserResponse;
import com.moviebooking.service.BookingService;
import com.moviebooking.service.UserService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final BookingService bookingService;

    public UserController(UserService userService, BookingService bookingService) {
        this.userService = userService;
        this.bookingService = bookingService;
    }

    @PostMapping
    public ResponseEntity<UserResponse> registerUser(@Valid @RequestBody CreateUserRequest request) {
        return ResponseEntity.status(201).body(userService.registerUser(request));
    }

    @GetMapping("/{email}/bookings")
    public ResponseEntity<List<BookingResponse>> getBookingHistory(@PathVariable String email) {
        return ResponseEntity.ok(bookingService.getBookingHistory(email));
    }
}
