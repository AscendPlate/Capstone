package com.accenture.capstone.controller;

import com.accenture.capstone.dto.*; // Your existing DTOs
import com.accenture.capstone.dto.auth.AuthRes;
import com.accenture.capstone.dto.auth.LoginReq;
import com.accenture.capstone.repository.CustomerRepo;
import com.accenture.capstone.utils.JwtUtil;
import org.springframework.http.*;
import org.springframework.security.authentication.*;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthenticationManager authManager;
    private final JwtUtil jwtUtil;
    private final CustomerRepo repo;

    public AuthController(AuthenticationManager authManager, JwtUtil jwtUtil, CustomerRepo repo) {
        this.authManager = authManager;
        this.jwtUtil = jwtUtil;
        this.repo = repo;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginReq req) {
        try {
            authManager.authenticate(new UsernamePasswordAuthenticationToken(req.email(), req.password()));
            var customer = repo.findByEmail(req.email()).orElseThrow();
            String token = jwtUtil.generate(customer.getEmail());
            return ResponseEntity.ok(new AuthRes(token, customer.getCustomerId(), customer.getEmail(), customer.getCustomerName()));
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Invalid email or password"));
        }
    }
}
