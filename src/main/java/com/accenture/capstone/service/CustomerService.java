
package com.accenture.capstone.service;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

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

    public CustomerService(
            CustomerRepo customerRepository,
            PasswordEncoder passwordEncoder) {

        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Customer> getAllCustomer() {
        return customerRepository.findAll();
    }

    public Customer createCustomer(SignUpReq req) {

        Customer customer = new Customer();

        customer.setEmail(req.email());

        // Use BCrypt consistently
        customer.setPasswordHash(
            passwordEncoder.encode(req.password())
        );

        customer.setCustomerName(req.fullName());
        customer.setDateOfBirth(req.dateOfBirth());
        customer.setPhoneNumber(req.phone());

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

        if (request.fullName() != null) {
            existing.setCustomerName(request.fullName());
        }

        return customerRepository.save(existing);
    }

    public void deleteCustomer(Long id) {
        customerRepository.deleteById(id);
    }
}
