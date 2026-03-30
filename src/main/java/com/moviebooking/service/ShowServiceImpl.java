package com.moviebooking.service;

import com.moviebooking.dto.response.ShowSeatResponse;
import com.moviebooking.exception.ShowNotFoundException;
import com.moviebooking.model.SeatCategory;
import com.moviebooking.model.Show;
import com.moviebooking.model.ShowSeat;
import com.moviebooking.model.ShowSeatStatus;
import com.moviebooking.repository.ShowRepository;
import com.moviebooking.repository.ShowSeatRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ShowServiceImpl implements ShowService {

    private final ShowRepository showRepository;
    private final ShowSeatRepository showSeatRepository;
    private final PricingEngine pricingEngine;

    public ShowServiceImpl(ShowRepository showRepository, ShowSeatRepository showSeatRepository, PricingEngine pricingEngine) {
        this.showRepository = showRepository;
        this.showSeatRepository = showSeatRepository;
        this.pricingEngine = pricingEngine;
    }

    @Override
    public List<ShowSeatResponse> getSeatMap(Long showId) {
        Show show = showRepository.findById(showId)
                .orElseThrow(() -> new ShowNotFoundException("Show not found: " + showId));
        int bookedSeatCount = (int) showSeatRepository.countByShowIdAndStatus(showId, ShowSeatStatus.BOOKED);
        int totalSeatCount = (int) showSeatRepository.countByShowId(showId);
        return showSeatRepository.findByShowIdOrderBySeatRowLabelAscSeatColumnNumberAsc(showId).stream()
                .map(showSeat -> new ShowSeatResponse(
                        showSeat.getId(),
                        showSeat.getSeat().getId(),
                        showSeat.getSeat().getRowLabel(),
                        showSeat.getSeat().getColumnNumber(),
                        showSeat.getSeat().getCategory(),
                        showSeat.getStatus(),
                        resolvePrice(showSeat, show, bookedSeatCount, totalSeatCount)
                ))
                .toList();
    }

    private BigDecimal resolvePrice(ShowSeat showSeat, Show show, int bookedSeatCount, int totalSeatCount) {
        if (showSeat.getFinalPrice() != null) {
            return showSeat.getFinalPrice();
        }
        SeatCategory category = showSeat.getSeat().getCategory();
        return pricingEngine.calculatePrice(show, category, bookedSeatCount, totalSeatCount);
    }
}
