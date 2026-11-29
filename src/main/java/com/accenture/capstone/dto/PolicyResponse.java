package com.accenture.capstone.dto;

import com.accenture.capstone.entity.CustomerPolicy;
import com.accenture.capstone.entity.CustomerPolicy.PolicyStatus;
import com.accenture.capstone.entity.InsuranceProduct.PremiumFrequency;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PolicyResponse(
        Long policyId,
        String policyNumber,
        String policyName,
        String policyType,
        Integer policyTermYears,
        LocalDate policyStartDate,
        LocalDate policyMaturityDate,
        PremiumFrequency premiumFrequency,
        BigDecimal premiumAmount,
        BigDecimal sumInsured,
        BigDecimal totalPremiumPayable,
        PolicyStatus policyStatus
) {
    public static PolicyResponse from(CustomerPolicy cp) {
        return new PolicyResponse(
                cp.getPolicyId(),
                cp.getPolicyNumber(),
                cp.getProduct().getPolicyName(),
                cp.getProduct().getPolicyType(),
                cp.getPolicyTermYears(),
                cp.getPolicyStartDate(),
                cp.getPolicyMaturityDate(),
                cp.getPremiumFrequency(),
                cp.getPremiumAmount(),
                cp.getSumInsured(),
                cp.getTotalPremiumPayable(),
                cp.getPolicyStatus()
        );
    }
}