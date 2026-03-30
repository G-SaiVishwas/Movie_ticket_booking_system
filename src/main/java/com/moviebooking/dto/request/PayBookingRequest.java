package com.moviebooking.dto.request;

import com.moviebooking.model.PaymentMethod;
import jakarta.validation.constraints.NotNull;

public record PayBookingRequest(@NotNull PaymentMethod paymentMethod) {
}
