package com.accenture.capstone.repository;

import com.accenture.capstone.entity.InsuranceProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InsuranceProductRepo extends JpaRepository<InsuranceProduct, Long> {
    List<InsuranceProduct> findByActiveTrue();
}