package com.moviebooking.service;

import com.moviebooking.dto.request.CreateMovieRequest;
import com.moviebooking.dto.request.CreatePricingRuleRequest;
import com.moviebooking.dto.request.CreateScreenRequest;
import com.moviebooking.dto.request.CreateShowRequest;
import com.moviebooking.dto.request.CreateTheaterRequest;
import com.moviebooking.dto.response.AdminShowResponse;
import com.moviebooking.dto.response.MovieResponse;
import com.moviebooking.dto.response.PricingRuleConfigResponse;
import com.moviebooking.dto.response.ScreenResponse;
import com.moviebooking.dto.response.TheaterResponse;
import com.moviebooking.exception.ResourceNotFoundException;
import com.moviebooking.model.City;
import com.moviebooking.model.Movie;
import com.moviebooking.model.PricingRuleConfig;
import com.moviebooking.model.Screen;
import com.moviebooking.model.Seat;
import com.moviebooking.model.SeatCategory;
import com.moviebooking.model.Show;
import com.moviebooking.model.ShowSeat;
import com.moviebooking.model.ShowSeatStatus;
import com.moviebooking.model.Theater;
import com.moviebooking.repository.CityRepository;
import com.moviebooking.repository.MovieRepository;
import com.moviebooking.repository.PricingRuleConfigRepository;
import com.moviebooking.repository.ScreenRepository;
import com.moviebooking.repository.SeatRepository;
import com.moviebooking.repository.ShowRepository;
import com.moviebooking.repository.ShowSeatRepository;
import com.moviebooking.repository.TheaterRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminServiceImpl implements AdminService {

    private final MovieRepository movieRepository;
    private final TheaterRepository theaterRepository;
    private final CityRepository cityRepository;
    private final ScreenRepository screenRepository;
    private final SeatRepository seatRepository;
    private final ShowRepository showRepository;
    private final ShowSeatRepository showSeatRepository;
    private final PricingRuleConfigRepository pricingRuleConfigRepository;

    public AdminServiceImpl(
            MovieRepository movieRepository,
            TheaterRepository theaterRepository,
            CityRepository cityRepository,
            ScreenRepository screenRepository,
            SeatRepository seatRepository,
            ShowRepository showRepository,
            ShowSeatRepository showSeatRepository,
            PricingRuleConfigRepository pricingRuleConfigRepository
    ) {
        this.movieRepository = movieRepository;
        this.theaterRepository = theaterRepository;
        this.cityRepository = cityRepository;
        this.screenRepository = screenRepository;
        this.seatRepository = seatRepository;
        this.showRepository = showRepository;
        this.showSeatRepository = showSeatRepository;
        this.pricingRuleConfigRepository = pricingRuleConfigRepository;
    }

    @Override
    @Transactional
    public MovieResponse addMovie(CreateMovieRequest request) {
        Movie movie = new Movie();
        movie.setTitle(request.title());
        movie.setDurationMinutes(request.durationMinutes());
        movie.setLanguage(request.language());
        movie.setGenre(request.genre());
        Movie savedMovie = movieRepository.save(movie);
        return new MovieResponse(
                savedMovie.getId(),
                savedMovie.getTitle(),
                savedMovie.getDurationMinutes(),
                savedMovie.getLanguage(),
                savedMovie.getGenre()
        );
    }

    @Override
    @Transactional
    public TheaterResponse addTheater(CreateTheaterRequest request) {
        City city = cityRepository.findById(request.cityId())
                .orElseThrow(() -> new ResourceNotFoundException("City not found: " + request.cityId()));
        Theater theater = new Theater();
        theater.setName(request.name());
        theater.setAddress(request.address());
        theater.setCity(city);
        Theater savedTheater = theaterRepository.save(theater);
        return new TheaterResponse(
                savedTheater.getId(),
                savedTheater.getName(),
                savedTheater.getAddress(),
                city.getId(),
                city.getName()
        );
    }

    @Override
    @Transactional
    public ScreenResponse addScreen(Long theaterId, CreateScreenRequest request) {
        Theater theater = theaterRepository.findById(theaterId)
                .orElseThrow(() -> new ResourceNotFoundException("Theater not found: " + theaterId));

        Screen screen = new Screen();
        screen.setName(request.name());
        screen.setTheater(theater);
        screen.setTotalRows(request.totalRows());
        screen.setTotalColumns(request.totalColumns());
        Screen savedScreen = screenRepository.save(screen);

        List<Seat> seats = new ArrayList<>();
        for (int row = 1; row <= request.totalRows(); row++) {
            for (int column = 1; column <= request.totalColumns(); column++) {
                Seat seat = new Seat();
                seat.setScreen(savedScreen);
                seat.setRowLabel(toRowLabel(row));
                seat.setColumnNumber(column);
                seat.setCategory(resolveCategory(row));
                seats.add(seat);
            }
        }
        seatRepository.saveAll(seats);

        return new ScreenResponse(
                savedScreen.getId(),
                savedScreen.getName(),
                theater.getId(),
                savedScreen.getTotalRows(),
                savedScreen.getTotalColumns(),
                seats.size()
        );
    }

    @Override
    @Transactional
    public AdminShowResponse addShow(CreateShowRequest request) {
        Movie movie = movieRepository.findById(request.movieId())
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found: " + request.movieId()));
        Screen screen = screenRepository.findById(request.screenId())
                .orElseThrow(() -> new ResourceNotFoundException("Screen not found: " + request.screenId()));

        Show show = new Show();
        show.setMovie(movie);
        show.setScreen(screen);
        show.setStartTime(request.startTime());
        show.setBasePriceStandard(request.basePriceStandard());
        show.setBasePricePremium(request.basePricePremium());
        show.setBasePriceRecliner(request.basePriceRecliner());
        Show savedShow = showRepository.save(show);

        List<Seat> seats = seatRepository.findByScreenIdOrderByRowLabelAscColumnNumberAsc(screen.getId());
        List<ShowSeat> showSeats = seats.stream().map(seat -> {
            ShowSeat showSeat = new ShowSeat();
            showSeat.setShow(savedShow);
            showSeat.setSeat(seat);
            showSeat.setStatus(ShowSeatStatus.AVAILABLE);
            return showSeat;
        }).toList();
        showSeatRepository.saveAll(showSeats);

        return new AdminShowResponse(
                savedShow.getId(),
                movie.getId(),
                screen.getId(),
                savedShow.getStartTime(),
                savedShow.getBasePriceStandard(),
                savedShow.getBasePricePremium(),
                savedShow.getBasePriceRecliner()
        );
    }

    @Override
    @Transactional
    public PricingRuleConfigResponse addPricingRule(CreatePricingRuleRequest request) {
        PricingRuleConfig config = new PricingRuleConfig();
        config.setRuleType(request.ruleType());
        config.setMultiplier(request.multiplier());
        config.setParameters(request.parameters());
        config.setActive(request.active() == null || request.active());
        PricingRuleConfig savedConfig = pricingRuleConfigRepository.save(config);
        return new PricingRuleConfigResponse(
                savedConfig.getId(),
                savedConfig.getRuleType(),
                savedConfig.getMultiplier(),
                savedConfig.getParameters(),
                savedConfig.isActive()
        );
    }

    private SeatCategory resolveCategory(int row) {
        if (row <= 2) {
            return SeatCategory.RECLINER;
        }
        if (row <= 5) {
            return SeatCategory.PREMIUM;
        }
        return SeatCategory.STANDARD;
    }

    private String toRowLabel(int rowNumber) {
        StringBuilder builder = new StringBuilder();
        int current = rowNumber;
        while (current > 0) {
            int remainder = (current - 1) % 26;
            builder.insert(0, (char) ('A' + remainder));
            current = (current - 1) / 26;
        }
        return builder.toString();
    }
}
