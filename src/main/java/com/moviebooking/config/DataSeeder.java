package com.moviebooking.config;

import com.moviebooking.model.City;
import com.moviebooking.model.Movie;
import com.moviebooking.model.PricingRuleConfig;
import com.moviebooking.model.PricingRuleType;
import com.moviebooking.model.Screen;
import com.moviebooking.model.Seat;
import com.moviebooking.model.SeatCategory;
import com.moviebooking.model.Show;
import com.moviebooking.model.ShowSeat;
import com.moviebooking.model.ShowSeatStatus;
import com.moviebooking.model.Theater;
import com.moviebooking.model.User;
import com.moviebooking.repository.CityRepository;
import com.moviebooking.repository.MovieRepository;
import com.moviebooking.repository.PricingRuleConfigRepository;
import com.moviebooking.repository.ScreenRepository;
import com.moviebooking.repository.SeatRepository;
import com.moviebooking.repository.ShowRepository;
import com.moviebooking.repository.ShowSeatRepository;
import com.moviebooking.repository.TheaterRepository;
import com.moviebooking.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder {

    private final CityRepository cityRepository;
    private final TheaterRepository theaterRepository;
    private final ScreenRepository screenRepository;
    private final SeatRepository seatRepository;
    private final MovieRepository movieRepository;
    private final ShowRepository showRepository;
    private final ShowSeatRepository showSeatRepository;
    private final UserRepository userRepository;
    private final PricingRuleConfigRepository pricingRuleConfigRepository;

    public DataSeeder(
            CityRepository cityRepository,
            TheaterRepository theaterRepository,
            ScreenRepository screenRepository,
            SeatRepository seatRepository,
            MovieRepository movieRepository,
            ShowRepository showRepository,
            ShowSeatRepository showSeatRepository,
            UserRepository userRepository,
            PricingRuleConfigRepository pricingRuleConfigRepository
    ) {
        this.cityRepository = cityRepository;
        this.theaterRepository = theaterRepository;
        this.screenRepository = screenRepository;
        this.seatRepository = seatRepository;
        this.movieRepository = movieRepository;
        this.showRepository = showRepository;
        this.showSeatRepository = showSeatRepository;
        this.userRepository = userRepository;
        this.pricingRuleConfigRepository = pricingRuleConfigRepository;
    }

    @PostConstruct
    public void seed() {
        if (cityRepository.count() > 0) {
            return;
        }

        List<City> cities = cityRepository.saveAll(List.of(
                city("Mumbai"),
                city("Delhi"),
                city("Bangalore")
        ));

        List<Screen> allScreens = new ArrayList<>();
        int theaterCounter = 1;
        for (City city : cities) {
            for (int i = 1; i <= 2; i++) {
                Theater theater = new Theater();
                theater.setName(city.getName() + " Theater " + i);
                theater.setAddress("Address " + theaterCounter + ", " + city.getName());
                theater.setCity(city);
                Theater savedTheater = theaterRepository.save(theater);

                for (int screenIndex = 1; screenIndex <= 2; screenIndex++) {
                    Screen screen = new Screen();
                    screen.setName("Screen " + screenIndex);
                    screen.setTheater(savedTheater);
                    screen.setTotalRows(8);
                    screen.setTotalColumns(10);
                    Screen savedScreen = screenRepository.save(screen);
                    allScreens.add(savedScreen);
                    seatRepository.saveAll(generateSeats(savedScreen, 8, 10));
                }
                theaterCounter++;
            }
        }

        List<Movie> movies = movieRepository.saveAll(List.of(
                movie("Interstellar", 169, "English", "Sci-Fi"),
                movie("3 Idiots", 171, "Hindi", "Drama"),
                movie("Inception", 148, "English", "Sci-Fi"),
                movie("Kantara", 148, "Kannada", "Action"),
                movie("Dune: Part Two", 166, "English", "Sci-Fi")
        ));

        int moviePointer = 0;
        int showOffsetHours = 2;
        for (Screen screen : allScreens) {
            for (int showNumber = 0; showNumber < 2; showNumber++) {
                Show show = new Show();
                show.setMovie(movies.get(moviePointer % movies.size()));
                show.setScreen(screen);
                show.setStartTime(LocalDateTime.now().plusHours(showOffsetHours + showNumber * 4));
                show.setBasePriceStandard(new BigDecimal("200.00").add(BigDecimal.valueOf(showNumber * 10L)));
                show.setBasePricePremium(new BigDecimal("300.00").add(BigDecimal.valueOf(showNumber * 15L)));
                show.setBasePriceRecliner(new BigDecimal("450.00").add(BigDecimal.valueOf(showNumber * 20L)));
                Show savedShow = showRepository.save(show);

                List<Seat> screenSeats = seatRepository.findByScreenIdOrderByRowLabelAscColumnNumberAsc(screen.getId());
                List<ShowSeat> showSeats = screenSeats.stream().map(seat -> {
                    ShowSeat showSeat = new ShowSeat();
                    showSeat.setShow(savedShow);
                    showSeat.setSeat(seat);
                    showSeat.setStatus(ShowSeatStatus.AVAILABLE);
                    return showSeat;
                }).toList();
                showSeatRepository.saveAll(showSeats);
                moviePointer++;
            }
            showOffsetHours += 1;
        }

        userRepository.saveAll(List.of(
                user("john@example.com", "John Mathews", "9000000001"),
                user("meera@example.com", "Meera Singh", "9000000002"),
                user("alex@example.com", "Alex Thomas", "9000000003"),
                user("priya@example.com", "Priya Nair", "9000000004"),
                user("rohit@example.com", "Rohit Sharma", "9000000005")
        ));

        pricingRuleConfigRepository.saveAll(List.of(
                pricingRule(PricingRuleType.DAY_OF_WEEK, new BigDecimal("1.20"), "{\"daysOfWeek\":[\"SATURDAY\",\"SUNDAY\"]}"),
                pricingRule(PricingRuleType.WEEK_OF_MONTH, new BigDecimal("1.15"), "{\"weekOfMonth\":4}"),
                pricingRule(PricingRuleType.OCCUPANCY_BASED, new BigDecimal("1.10"), "{\"minOccupancyPercent\":50}")
        ));
    }

    private City city(String name) {
        City city = new City();
        city.setName(name);
        return city;
    }

    private Movie movie(String title, int durationMinutes, String language, String genre) {
        Movie movie = new Movie();
        movie.setTitle(title);
        movie.setDurationMinutes(durationMinutes);
        movie.setLanguage(language);
        movie.setGenre(genre);
        return movie;
    }

    private User user(String email, String name, String phoneNumber) {
        User user = new User();
        user.setEmail(email);
        user.setName(name);
        user.setPhoneNumber(phoneNumber);
        return user;
    }

    private PricingRuleConfig pricingRule(PricingRuleType type, BigDecimal multiplier, String parameters) {
        PricingRuleConfig config = new PricingRuleConfig();
        config.setRuleType(type);
        config.setMultiplier(multiplier);
        config.setParameters(parameters);
        config.setActive(true);
        return config;
    }

    private List<Seat> generateSeats(Screen screen, int totalRows, int totalColumns) {
        List<Seat> seats = new ArrayList<>();
        for (int row = 1; row <= totalRows; row++) {
            for (int column = 1; column <= totalColumns; column++) {
                Seat seat = new Seat();
                seat.setScreen(screen);
                seat.setRowLabel(toRowLabel(row));
                seat.setColumnNumber(column);
                seat.setCategory(resolveCategory(row));
                seats.add(seat);
            }
        }
        return seats;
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
