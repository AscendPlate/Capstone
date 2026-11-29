package com.accenture.capstone.repository;

import com.accenture.capstone.entity.PremiumInstallment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PremiumInstallmentRepo extends JpaRepository<PremiumInstallment, Long> {
    List<PremiumInstallment> findByPolicyPolicyIdOrderByInstallmentNumberAsc(Long policyId);
}