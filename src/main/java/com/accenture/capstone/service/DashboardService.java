package com.accenture.capstone.service;

import com.accenture.capstone.dto.PolicyResponse;
import com.accenture.capstone.dto.ProductRes;
import com.accenture.capstone.entity.Customer;
import com.accenture.capstone.repository.CustomerPolicyRepo;
import com.accenture.capstone.repository.CustomerRepo;
import com.accenture.capstone.repository.InsuranceProductRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final InsuranceProductRepo productRepo;
    private final CustomerPolicyRepo policyRepo;
    private final CustomerRepo customerRepo;

    public DashboardService(
            InsuranceProductRepo productRepo,
            CustomerPolicyRepo policyRepo,
            CustomerRepo customerRepo) {
        this.productRepo = productRepo;
        this.policyRepo = policyRepo;
        this.customerRepo = customerRepo;
    }

    // FR-1C (Public): All active products
    public List<ProductRes> getAllActiveProducts() {
        return productRepo.findByActiveTrue().stream()
                .map(ProductRes::from)
                .toList();
    }

    // FR-1B (Auth): Customer's registered policies
    public List<PolicyResponse> getCustomerPolicies(String email) {
        Customer customer = getCustomerByEmail(email);
        return policyRepo.findByCustomerCustomerId(customer.getCustomerId()).stream()
                .map(PolicyResponse::from)
                .toList();
    }

    // FR-1C (Auth): Active products excluding ones the customer already registered for
    public List<ProductRes> getAvailableProductsForCustomer(String email) {
        Customer customer = getCustomerByEmail(email);

        Set<Long> ownedProductIds = policyRepo.findByCustomerCustomerId(customer.getCustomerId()).stream()
                .map(policy -> policy.getProduct().getProductId())
                .collect(Collectors.toSet());

        return productRepo.findByActiveTrue().stream()
                .filter(product -> !ownedProductIds.contains(product.getProductId()))
                .map(ProductRes::from)
                .toList();
    }

    private Customer getCustomerByEmail(String email) {
        return customerRepo.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found: " + email));
    }
}
