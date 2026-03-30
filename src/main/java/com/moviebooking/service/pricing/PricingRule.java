package com.moviebooking.service.pricing;

import com.moviebooking.model.Show;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface PricingRule {
    boolean applies(Show show, LocalDateTime showTime, int bookedSeatCount, int totalSeatCount);

    BigDecimal multiplier();
}
