package com.accenture.capstone.service;

import com.accenture.capstone.dto.PolicyRegistrationReq;
import com.accenture.capstone.dto.PolicyRegistrationRes;
import com.accenture.capstone.entity.Customer;
import com.accenture.capstone.entity.CustomerPolicy;
import com.accenture.capstone.entity.CustomerPolicy.PolicyStatus;
import com.accenture.capstone.entity.InsuranceProduct;
import com.accenture.capstone.entity.InsuranceProduct.PremiumFrequency;
import com.accenture.capstone.entity.PremiumInstallment;
import com.accenture.capstone.entity.PremiumInstallment.PaymentStatus;
import com.accenture.capstone.repository.CustomerPolicyRepo;
import com.accenture.capstone.repository.CustomerRepo;
import com.accenture.capstone.repository.InsuranceProductRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Period;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class PolicyRegistrationService {

    private final CustomerRepo customerRepo;
    private final InsuranceProductRepo productRepo;
    private final CustomerPolicyRepo policyRepo;

    public PolicyRegistrationService(
            CustomerRepo customerRepo,
            InsuranceProductRepo productRepo,
            CustomerPolicyRepo policyRepo) {
        this.customerRepo = customerRepo;
        this.productRepo = productRepo;
        this.policyRepo = policyRepo;
    }

    @Transactional
    public PolicyRegistrationRes registerPolicy(String customerEmail, PolicyRegistrationReq req) {
        Customer customer = customerRepo.findByEmail(customerEmail)
                .orElseThrow(() -> new IllegalArgumentException("Authenticated customer not found"));

        InsuranceProduct product = productRepo.findById(req.productId())
                .filter(p -> Boolean.TRUE.equals(p.getActive())) // change to p.getActive() if field is named active
                .orElseThrow(() -> new IllegalArgumentException("Active insurance product not found"));

        // 1. Validate customer DOB and entry age eligibility
        LocalDate dob = customer.getDateOfBirth();
        LocalDate today = LocalDate.now();
        if (dob == null || dob.isAfter(today)) {
            throw new IllegalStateException("Customer date of birth is missing or in the future");
        }

        int age = Period.between(dob, today).getYears();
        if (age < product.getMinEntryAge() || age > product.getMaxEntryAge()) {
            throw new IllegalStateException(
                    "Customer age (%d) is outside eligible entry age (%d - %d) for %s"
                            .formatted(age, product.getMinEntryAge(), product.getMaxEntryAge(), product.getPolicyName()));
        }

        // 2. Prevent duplicate registration for same customer + product
        if (policyRepo.existsByCustomerCustomerIdAndProductProductId(customer.getCustomerId(), product.getProductId())) {
            throw new IllegalStateException("Customer is already registered for product: " + product.getPolicyName());
        }

        // 3. Validate positive financial & term values
        int termYears = product.getPolicyTermYears();
        if (termYears <= 0
                || product.getPremiumAmount().compareTo(BigDecimal.ZERO) <= 0
                || product.getSumInsured().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalStateException("Policy term, premium amount, and sum insured must be positive");
        }

        // 4. Date and total premium calculations
        LocalDate startDate = (req.policyStartDate() != null) ? req.policyStartDate() : today;
        if (startDate.isBefore(today)) {
            throw new IllegalStateException("Policy start date cannot be in the past");
        }

        LocalDate maturityDate = startDate.plusYears(termYears).minusDays(1);
        if (!maturityDate.isAfter(startDate)) {
            throw new IllegalStateException("Maturity date must be after start date");
        }

        PremiumFrequency frequency = product.getPremiumFrequency();
        int installmentsPerYear = resolveInstallmentsPerYear(frequency);
        int totalInstallments = termYears * installmentsPerYear;
        int monthsPerInstallment = 12 / installmentsPerYear;

        BigDecimal totalPremiumPayable = product.getPremiumAmount()
                .multiply(BigDecimal.valueOf(totalInstallments));

        // 5. Build CustomerPolicy
        CustomerPolicy policy = new CustomerPolicy();
        policy.setPolicyNumber(generateUniquePolicyNumber());
        policy.setCustomer(customer);
        policy.setProduct(product);
        policy.setPolicyStartDate(startDate);
        policy.setPolicyMaturityDate(maturityDate);
        policy.setPolicyTermYears(termYears);
        policy.setPremiumFrequency(frequency);
        policy.setPremiumAmount(product.getPremiumAmount());
        policy.setSumInsured(product.getSumInsured());
        policy.setTotalPremiumPayable(totalPremiumPayable);
        policy.setPolicyStatus(PolicyStatus.ACTIVE);

        // 6. Generate and attach PremiumInstallment schedule (persisted via CascadeType.ALL)
        List<PremiumInstallment> schedule = buildInstallmentSchedule(
                policy, startDate, totalInstallments, monthsPerInstallment);
        policy.setInstallments(schedule);

        CustomerPolicy savedPolicy = policyRepo.save(policy);

        return new PolicyRegistrationRes(
                savedPolicy.getPolicyId(),
                savedPolicy.getPolicyNumber(),
                customer.getCustomerName(),
                customer.getDateOfBirth(),
                customer.getPhoneNumber(),
                product.getPolicyType(), // use product.getPolicyType() directly if String
                product.getPolicyName(),
                savedPolicy.getPolicyTermYears(),
                savedPolicy.getPolicyStartDate(),
                savedPolicy.getPolicyMaturityDate(),
                savedPolicy.getPremiumFrequency(),
                savedPolicy.getPremiumAmount(),
                savedPolicy.getSumInsured(),
                savedPolicy.getTotalPremiumPayable(),
                savedPolicy.getPolicyStatus(),
                schedule.size(),
                "Policy registered successfully with Policy Number: " + savedPolicy.getPolicyNumber()
        );
    }

    private int resolveInstallmentsPerYear(PremiumFrequency frequency) {
        return switch (frequency) {
            case MONTHLY -> 12;
            case QUARTERLY -> 4;
            case HALF_YEARLY -> 2;
            case YEARLY -> 1;
        };
    }

    private List<PremiumInstallment> buildInstallmentSchedule(
            CustomerPolicy policy, LocalDate startDate, int totalCount, int stepMonths) {
        List<PremiumInstallment> schedule = new ArrayList<>(totalCount);
        for (int i = 0; i < totalCount; i++) {
            LocalDate dueDate = startDate.plusMonths((long) i * stepMonths);
            PremiumInstallment inst = new PremiumInstallment();
            inst.setPolicy(policy);
            inst.setInstallmentNumber(i + 1);
            inst.setDueDate(dueDate);
            inst.setGracePeriodEndDate(dueDate.plusMonths(1));
            inst.setPremiumAmount(policy.getPremiumAmount());
            inst.setPenaltyAmount(BigDecimal.ZERO);
            inst.setAmountPaid(BigDecimal.ZERO);
            inst.setPaymentStatus(PaymentStatus.PENDING);
            schedule.add(inst);
        }
        return schedule;
    }

    private String generateUniquePolicyNumber() {
        long seq = policyRepo.count() + 1;
        int suffix = ThreadLocalRandom.current().nextInt(100, 999);
        return "HDP-%d-%04d%d".formatted(Year.now().getValue(), seq, suffix);
    }
}