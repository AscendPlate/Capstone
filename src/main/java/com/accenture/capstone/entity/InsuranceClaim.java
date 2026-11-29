package com.accenture.capstone.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "insurance_claims")
public class InsuranceClaim {

    public enum DocumentStatus {
        PENDING, VERIFIED, REJECTED
    }

    public enum PremiumComplianceStatus {
        PENDING, COMPLIANT, NON_COMPLIANT
    }

    public enum ClaimStatus {
        SUBMITTED, PENDING_DOCUMENTS, PENDING_REVIEW, PENDING_APPROVAL, APPROVED, REJECTED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "claim_id")
    private Long claimId;

    @Column(name = "claim_number", length = 50, unique = true, nullable = false)
    private String claimNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "policy_id", nullable = false, foreignKey = @ForeignKey(name = "fk_claim_policy"))
    private CustomerPolicy policy;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false, foreignKey = @ForeignKey(name = "fk_claim_customer"))
    private Customer customer;

    @Column(name = "claim_date", nullable = false)
    private LocalDate claimDate;

    @Column(name = "claim_amount", precision = 15, scale = 2, nullable = false)
    private BigDecimal claimAmount;

    @Column(name = "claim_description", columnDefinition = "TEXT", nullable = false)
    private String claimDescription;

    @Column(name = "documents_attached")
    private Boolean documentsAttached = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "document_status", length = 30)
    private DocumentStatus documentStatus = DocumentStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(name = "premium_compliance_status", length = 30)
    private PremiumComplianceStatus premiumComplianceStatus = PremiumComplianceStatus.PENDING;

    @Column(name = "ai_assessment_summary", columnDefinition = "TEXT")
    private String aiAssessmentSummary;

    @Enumerated(EnumType.STRING)
    @Column(name = "claim_status", length = 30)
    private ClaimStatus claimStatus = ClaimStatus.SUBMITTED;

    @Column(name = "decision_reason", columnDefinition = "TEXT")
    private String decisionReason;

    @Column(name = "approver_id", length = 100)
    private String approverId;

    @Column(name = "decision_timestamp")
    private LocalDateTime decisionTimestamp;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (this.documentsAttached == null) {
            this.documentsAttached = false;
        }
        if (this.documentStatus == null) {
            this.documentStatus = DocumentStatus.PENDING;
        }
        if (this.premiumComplianceStatus == null) {
            this.premiumComplianceStatus = PremiumComplianceStatus.PENDING;
        }
        if (this.claimStatus == null) {
            this.claimStatus = ClaimStatus.SUBMITTED;
        }
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }
}