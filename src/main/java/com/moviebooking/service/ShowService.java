package com.moviebooking.service;

import com.moviebooking.dto.response.ShowSeatResponse;
import java.util.List;

public interface ShowService {
    List<ShowSeatResponse> getSeatMap(Long showId);
}
