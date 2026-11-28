package com.accenture.capstone.dto;

public record AuthRes(
        String token,
        Long customerId,
        String fullName,
        String email
) {}
