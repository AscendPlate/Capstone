package com.accenture.capstone.dto.auth;

public record AuthRes(
        String token,
        Long customerId,
        String customerName,
        String email
) {}
