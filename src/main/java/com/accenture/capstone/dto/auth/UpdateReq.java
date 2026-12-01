package com.accenture.capstone.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Email;

public record UpdateReq (
        @Email String email,
        String customerName,
        java.time.LocalDate dateOfBirth,
        String phoneNumber,
        String address
) {}
    
