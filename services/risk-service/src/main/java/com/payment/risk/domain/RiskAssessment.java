package com.payment.risk.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

/**
 * Risk Assessment entity.
 */
@Entity
@Table(name = "risk_assessments", indexes = {
        @Index(name = "idx_ra_transaction", columnList = "transaction_id"),
        @Index(name = "idx_ra_user", columnList = "user_id")
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RiskAssessment {

    @Id
    @Column(columnDefinition = "UUID")
    private UUID id;

    @Column(name = "transaction_id", nullable = false)
    private UUID transactionId;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "risk_score", nullable = false)
    private Integer riskScore;

    @Enumerated(EnumType.STRING)
    @Column(name = "risk_level", nullable = false, length = 20)
    private RiskLevel riskLevel;

    @Enumerated(EnumType.STRING)
    @Column(name = "assessment_result", nullable = false, length = 50)
    private AssessmentResult assessmentResult;

    @Column(name = "triggered_rules", columnDefinition = "jsonb")
    private String triggeredRules;

    @Column(name = "assessment_data", columnDefinition = "jsonb")
    private String assessmentData;

    @Column(name = "assessed_at", nullable = false)
    private Instant assessedAt;

    @Column(name = "assessed_by", length = 100)
    private String assessedBy;

    @Builder
    public RiskAssessment(UUID transactionId, UUID userId, Integer riskScore,
                          RiskLevel riskLevel, AssessmentResult assessmentResult,
                          String assessedBy) {
        this.id = UUID.randomUUID();
        this.transactionId = transactionId;
        this.userId = userId;
        this.riskScore = riskScore;
        this.riskLevel = riskLevel;
        this.assessmentResult = assessmentResult;
        this.assessedAt = Instant.now();
        this.assessedBy = assessedBy;
    }

    public enum RiskLevel {
        LOW, MEDIUM, HIGH, CRITICAL
    }

    public enum AssessmentResult {
        APPROVED, REVIEW, BLOCKED
    }
}
