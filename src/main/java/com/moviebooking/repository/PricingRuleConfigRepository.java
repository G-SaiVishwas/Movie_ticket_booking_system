package com.moviebooking.repository;

import com.moviebooking.model.PricingRuleConfig;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PricingRuleConfigRepository extends JpaRepository<PricingRuleConfig, Long> {
    List<PricingRuleConfig> findByActiveTrue();
}
