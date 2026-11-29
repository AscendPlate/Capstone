package com.accenture.capstone.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

import com.accenture.capstone.entity.Customer;

public interface CustomerRepo extends JpaRepository<Customer, Long> {
    public Optional<Customer> findByEmail(String email);
}
