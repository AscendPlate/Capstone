package com.accenture.capstone.controller;

import com.accenture.capstone.dto.ProductRes;
import com.accenture.capstone.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final DashboardService dashboardService;

    public ProductController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public ResponseEntity<List<ProductRes>> getPublicCatalog() {
        return ResponseEntity.ok(dashboardService.getAllActiveProducts());
    }
} 