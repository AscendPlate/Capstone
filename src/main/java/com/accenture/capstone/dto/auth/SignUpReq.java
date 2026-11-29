package com.accenture.capstone.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record SignUpReq (
        @NotBlank @Email String email,
        @NotBlank String password,
        @NotBlank String fullName
) {} 

