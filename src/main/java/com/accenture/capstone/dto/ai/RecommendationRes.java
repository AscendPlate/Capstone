package com.accenture.capstone.dto.ai;

import com.accenture.capstone.entity.InsuranceProduct;
import com.accenture.capstone.entity.InsuranceProduct.PremiumFrequency;
import com.accenture.capstone.entity.PolicyRecommendation;

import java.math.BigDecimal;

public record RecommendationRes(
        Long recommendationId,
        Long productId,
        String productCode,
        String policyName,
        String policyType,
        Integer policyTermYears,
        BigDecimal sumInsured,
        PremiumFrequency premiumFrequency,
        BigDecimal premiumAmount,
        String recommendationReason,
        String suitabilityDescription
) {
    public static RecommendationRes from(PolicyRecommendation rec) {
        InsuranceProduct p = rec.getProduct();
        return new RecommendationRes(
                rec.getRecommendationId(),
                p.getProductId(),
                p.getProductCode(),
                p.getPolicyName(),
                p.getPolicyType().toString(),
                p.getPolicyTermYears(),
                p.getSumInsured(),
                p.getPremiumFrequency(),
                p.getPremiumAmount(),
                rec.getRecommendationReason(),
                rec.getSuitabilityDescription()
        );
    }
}