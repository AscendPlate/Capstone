package com.accenture.capstone.dto;

import com.accenture.capstone.entity.CustomerPolicy.PolicyStatus;
import com.accenture.capstone.entity.InsuranceProduct.PremiumFrequency;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PolicyRegistrationRes(
        Long policyId,
        String policyNumber,
        String customerName,
        LocalDate dateOfBirth,
        String phoneNumber,
        String policyType,
        String policyName,
        Integer policyTermYears,
        LocalDate policyStartDate,
        LocalDate policyMaturityDate,
        PremiumFrequency premiumFrequency,
        BigDecimal premiumAmount,
        BigDecimal sumInsured,
        BigDecimal totalPremiumPayable,
        PolicyStatus policyStatus,
        int totalInstallmentsGenerated,
        String message
) {}
