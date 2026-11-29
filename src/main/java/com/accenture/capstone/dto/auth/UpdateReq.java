package com.accenture.capstone.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record UpdateReq (
        @NotBlank @Email String email,
        @NotBlank String fullName,
        java.time.LocalDate dateOfBirth,
        String status
) {}
    