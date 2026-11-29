package com.accenture.capstone.repository;

import com.accenture.capstone.entity.CustomerPolicy;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CustomerPolicyRepo extends JpaRepository<CustomerPolicy, Long> {
    List<CustomerPolicy> findByCustomerCustomerId(Long customerId);

    public boolean existsByCustomerCustomerIdAndProductProductId(Long customerId, Long productId);
}
