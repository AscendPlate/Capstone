package com.accenture.capstone.dto;

import com.accenture.capstone.entity.InsuranceProduct;
import com.accenture.capstone.entity.InsuranceProduct.PremiumFrequency;
import java.math.BigDecimal;

public record ProductRes(
        Long productId,
        String productCode,
        String policyName,
        String policyType,
        Integer policyTermYears,
        PremiumFrequency premiumFrequency,
        BigDecimal premiumAmount,
        BigDecimal sumInsured
) {
    public static ProductRes from(InsuranceProduct p) {
        return new ProductRes(
                p.getProductId(),
                p.getProductCode(),
                p.getPolicyName(),
                p.getPolicyType(),
                p.getPolicyTermYears(),
                p.getPremiumFrequency(),
                p.getPremiumAmount(),
                p.getSumInsured()
        );
    }
}