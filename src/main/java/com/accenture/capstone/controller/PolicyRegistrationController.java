package com.accenture.capstone.controller;

import com.accenture.capstone.dto.PolicyRegistrationReq;
import com.accenture.capstone.dto.PolicyRegistrationRes;
import com.accenture.capstone.service.PolicyRegistrationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/api/policies")
public class PolicyRegistrationController {

    private final PolicyRegistrationService registrationService;

    public PolicyRegistrationController(PolicyRegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerPolicy(
            @Valid @RequestBody PolicyRegistrationReq request,
            Principal principal) {
        try {
            PolicyRegistrationRes response =
                    registrationService.registerPolicy(principal.getName(), request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", e.getMessage()));
        }
    }
}