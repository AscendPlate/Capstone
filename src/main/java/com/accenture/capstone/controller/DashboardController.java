package com.accenture.capstone.controller;

import com.accenture.capstone.dto.PolicyResponse;
import com.accenture.capstone.dto.ProductRes;
import com.accenture.capstone.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/policies")
    public ResponseEntity<List<PolicyResponse>> getMyPolicies(Principal principal) {
        return ResponseEntity.ok(dashboardService.getCustomerPolicies(principal.getName()));
    }

    @GetMapping("/available-products")
    public ResponseEntity<List<ProductRes>> getAvailableProducts(Principal principal) {
        return ResponseEntity.ok(dashboardService.getAvailableProductsForCustomer(principal.getName()));
    }
}
