package com.accenture.capstone.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "insurance_products")
@Getter
@Setter
public class InsuranceProduct {

    public enum PremiumFrequency {
        MONTHLY, QUARTERLY, HALF_YEARLY, YEARLY
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "product_id")
    private Long productId;

    @Column(name = "product_code", length = 30, unique = true, nullable = false)
    private String productCode;

    @Column(name = "policy_name", length = 150, nullable = false)
    private String policyName;

    @Column(name = "policy_type", length = 50, nullable = false)
    private String policyType;

    @Column(name = "policy_term_years", nullable = false)
    private Integer policyTermYears;

    @Column(name = "sum_insured", precision = 15, scale = 2, nullable = false)
    private BigDecimal sumInsured;

    @Enumerated(EnumType.STRING)
    @Column(name = "premium_frequency", length = 20, nullable = false)
    private PremiumFrequency premiumFrequency;

    @Column(name = "premium_amount", precision = 15, scale = 2, nullable = false)
    private BigDecimal premiumAmount;

    @Column(name = "min_entry_age")
    private Integer minEntryAge = 18;

    @Column(name = "max_entry_age")
    private Integer maxEntryAge = 65;

    @Column(name = "active")
    private Boolean active = true;

    @OneToMany(mappedBy = "product")
    private List<CustomerPolicy> customerPolicies = new ArrayList<>();

    @OneToMany(mappedBy = "product")
    private List<PolicyRecommendation> recommendations = new ArrayList<>();
}