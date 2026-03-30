package com.moviebooking.service;

import com.moviebooking.model.SeatCategory;
import com.moviebooking.model.Show;
import java.math.BigDecimal;

public interface PricingEngine {
    BigDecimal calculatePrice(Show show, SeatCategory seatCategory, int bookedSeatCount, int totalSeatCount);
}
