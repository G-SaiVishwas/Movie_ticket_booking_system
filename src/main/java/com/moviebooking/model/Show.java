package com.moviebooking.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "show")
public class Show {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "movie_id", nullable = false)
    private Movie movie;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "screen_id", nullable = false)
    private Screen screen;

    @Column(nullable = false)
    private LocalDateTime startTime;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal basePriceStandard;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal basePricePremium;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal basePriceRecliner;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Movie getMovie() {
        return movie;
    }

    public void setMovie(Movie movie) {
        this.movie = movie;
    }

    public Screen getScreen() {
        return screen;
    }

    public void setScreen(Screen screen) {
        this.screen = screen;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public BigDecimal getBasePriceStandard() {
        return basePriceStandard;
    }

    public void setBasePriceStandard(BigDecimal basePriceStandard) {
        this.basePriceStandard = basePriceStandard;
    }

    public BigDecimal getBasePricePremium() {
        return basePricePremium;
    }

    public void setBasePricePremium(BigDecimal basePricePremium) {
        this.basePricePremium = basePricePremium;
    }

    public BigDecimal getBasePriceRecliner() {
        return basePriceRecliner;
    }

    public void setBasePriceRecliner(BigDecimal basePriceRecliner) {
        this.basePriceRecliner = basePriceRecliner;
    }
}
