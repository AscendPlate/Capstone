package com.accenture.capstone.repository;

import com.accenture.capstone.entity.PolicyRecommendation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PolicyRecommendationRepo extends JpaRepository<PolicyRecommendation, Long> {
    List<PolicyRecommendation> findByCustomerCustomerIdOrderByCreatedAtDesc(Long customerId);
}