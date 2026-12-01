
package com.accenture.capstone.service;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import com.accenture.capstone.entity.Customer;
import com.accenture.capstone.repository.CustomerRepo;
import com.accenture.capstone.dto.auth.SignUpReq;
import com.accenture.capstone.dto.auth.UpdateReq;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;

@Service
public class CustomerService {

    private final CustomerRepo customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final String commonPassword;

    public CustomerService(
            CustomerRepo customerRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.auth.common-password}") String commonPassword) {

        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
        this.commonPassword = commonPassword;
    }

    public List<Customer> getAllCustomer() {
        return customerRepository.findAll();
    }

    public Customer createCustomer(SignUpReq req) {
        if (!commonPassword.equals(req.password())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Use the configured shared password");
        }

        Customer customer = new Customer();

        customer.setEmail(req.email());

        customer.setPasswordHash(
            passwordEncoder.encode(commonPassword)
        );

        customer.setCustomerName(req.customerName());
        customer.setDateOfBirth(req.dateOfBirth());
        customer.setPhoneNumber(req.phoneNumber());

        return customerRepository.save(customer);
    }

    public Customer getCustomerById(long id) {
        return customerRepository.findById(id).orElse(null);
    }

    public Customer getCustomerByEmail(String email) {
        return customerRepository.findByEmail(email).orElse(null);
    }

    @Transactional
    public Customer updateCustomer(Long id, UpdateReq request) {

        Customer existing = customerRepository.findById(id)
                .orElseThrow(() ->
                    new EntityNotFoundException(
                        "Customer not found with id: " + id
                    )
                );

        if (request.email() != null) {
            existing.setEmail(request.email());
        }

        if (request.dateOfBirth() != null) {
            existing.setDateOfBirth(request.dateOfBirth());
        }

        if (request.customerName() != null) {
            existing.setCustomerName(request.customerName());
        }

        if (request.phoneNumber() != null) {
            existing.setPhoneNumber(request.phoneNumber());
        }

        if (request.address() != null) {
            existing.setAddress(request.address());
        }

        return customerRepository.save(existing);
    }

    public void deleteCustomer(Long id) {
        customerRepository.deleteById(id);
    }
}
