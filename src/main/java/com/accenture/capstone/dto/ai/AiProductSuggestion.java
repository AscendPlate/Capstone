package com.accenture.capstone.dto.ai;

public record AiProductSuggestion(
        String productCode,
        String recommendationReason,
        String suitabilityDescription
) {}