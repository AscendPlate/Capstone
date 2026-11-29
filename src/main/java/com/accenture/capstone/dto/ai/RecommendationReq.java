package com.accenture.capstone.dto.ai;

import java.time.LocalDate;

public record RecommendationReq(
        LocalDate dateOfBirth,
        String insuranceGoals,
        Integer preferredTermYears,
        String preferredPolicyType
) {}