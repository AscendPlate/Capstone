package com.accenture.capstone.controller;

import com.accenture.capstone.dto.ai.RecommendationReq;
import com.accenture.capstone.dto.ai.RecommendationRes;
import com.accenture.capstone.service.AiRecommendationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/recommendations")
public class AiRecommendationController {

    private final AiRecommendationService recommendationService;

    public AiRecommendationController(AiRecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    @PostMapping
    public ResponseEntity<?> generateRecommendations(
            @RequestBody(required = false) RecommendationReq request,
            Principal principal) {
        try {
            List<RecommendationRes> results =
                    recommendationService.generateRecommendations(principal.getName(), request);
            return ResponseEntity.ok(results);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/history")
    public ResponseEntity<List<RecommendationRes>> getMyRecommendationHistory(Principal principal) {
        return ResponseEntity.ok(
                recommendationService.getCustomerRecommendationHistory(principal.getName())
        );
    }
}