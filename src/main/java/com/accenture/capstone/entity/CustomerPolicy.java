package com.accenture.capstone.entity;

import com.accenture.capstone.entity.InsuranceProduct.PremiumFrequency;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Entity
@Table(
    name = "customer_policies",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_customer_product", columnNames = {"customer_id", "product_id"})
    }
)
@Getter
@Setter
public class CustomerPolicy {

    public enum PolicyStatus {
        ACTIVE, LAPSED, MATURED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "policy_id")
    private Long policyId;

    @Column(name = "policy_number", length = 40, unique = true, nullable = false)
    private String policyNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false, foreignKey = @ForeignKey(name = "fk_policy_customer"))
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false, foreignKey = @ForeignKey(name = "fk_policy_product"))
    private InsuranceProduct product;

    @Column(name = "policy_start_date", nullable = false)
    private LocalDate policyStartDate;

    @Column(name = "policy_maturity_date", nullable = false)
    private LocalDate policyMaturityDate;

    @Column(name = "policy_term_years", nullable = false)
    private Integer policyTermYears;

    @Enumerated(EnumType.STRING)
    @Column(name = "premium_frequency", length = 20, nullable = false)
    private PremiumFrequency premiumFrequency;

    @Column(name = "premium_amount", precision = 15, scale = 2, nullable = false)
    private BigDecimal premiumAmount;

    @Column(name = "sum_insured", precision = 15, scale = 2, nullable = false)
    private BigDecimal sumInsured;

    @Column(name = "total_premium_payable", precision = 15, scale = 2, nullable = false)
    private BigDecimal totalPremiumPayable;

    @Enumerated(EnumType.STRING)
    @Column(name = "policy_status", length = 20)
    private PolicyStatus policyStatus = PolicyStatus.ACTIVE;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "policy", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PremiumInstallment> installments = new ArrayList<>();

    @OneToMany(mappedBy = "policy", cascade = CascadeType.ALL)
    private List<InsuranceClaim> claims = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        if (this.policyStatus == null) {
            this.policyStatus = PolicyStatus.ACTIVE;
        }
    }
}