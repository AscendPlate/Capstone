package com.accenture.capstone.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.accenture.capstone.entity.Customer;

public interface CustomerRepository extends JpaRepository<Customer, Integer> {
    
}
