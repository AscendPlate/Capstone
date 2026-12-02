package com.accenture.capstone.controller;

import com.accenture.capstone.dto.auth.AuthRes;
import com.accenture.capstone.dto.auth.LoginReq;
import com.accenture.capstone.repository.CustomerRepo;
import com.accenture.capstone.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final JwtUtil jwtUtil;
    private final CustomerRepo repo;
    private final String commonPassword;

    public AuthController(JwtUtil jwtUtil, CustomerRepo repo,
                          @Value("${app.auth.common-password}") String commonPassword) {
        this.jwtUtil = jwtUtil;
        this.repo = repo;
        this.commonPassword = commonPassword;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginReq req) {
        var customer = repo.findByEmail(req.email()).orElse(null);
        boolean passwordMatches = MessageDigest.isEqual(
                req.password().getBytes(StandardCharsets.UTF_8),
                commonPassword.getBytes(StandardCharsets.UTF_8));
        if (customer == null || !passwordMatches) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Invalid email or password"));
        }
        String token = jwtUtil.generate(customer.getEmail());
        return ResponseEntity.ok(new AuthRes(token, customer.getCustomerId(), customer.getCustomerName(), customer.getEmail()));
    }
}
