package com.accenture.capstone.controller;

import com.accenture.capstone.dto.CustomerRes;
import com.accenture.capstone.dto.auth.SignUpReq;
import com.accenture.capstone.dto.auth.UpdateReq;
import com.accenture.capstone.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping
    public ResponseEntity<CustomerRes> createCustomer(@Valid @RequestBody SignUpReq req) throws Exception {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(CustomerRes.from(customerService.createCustomer(req)));
    }

    @GetMapping("/me")
    public ResponseEntity<CustomerRes> getLoggedInCustomer(Principal principal) {
        return ResponseEntity.ok(
                CustomerRes.from(customerService.getCustomerByEmail(principal.getName()))
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerRes> getCustomerById(@PathVariable Long id) {
        return ResponseEntity.ok(
                CustomerRes.from(customerService.getCustomerById(id))
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<CustomerRes> updateCustomer(
            @PathVariable Long id,
            @Valid @RequestBody UpdateReq request) {
        return ResponseEntity.ok(
                CustomerRes.from(customerService.updateCustomer(id, request))
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCustomer(@PathVariable Long id) {
        customerService.deleteCustomer(id);
        return ResponseEntity.noContent().build();
    }
}