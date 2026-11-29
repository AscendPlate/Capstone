package com.accenture.capstone.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record PolicyRegistrationReq(
        @NotNull(message = "Product ID is required")
        Long productId,

        LocalDate policyStartDate,

        Long recommendationItemId
) {}