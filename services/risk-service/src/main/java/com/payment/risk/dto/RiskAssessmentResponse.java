package com.payment.risk.dto;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class RiskAssessmentResponse {
    private UUID id;
    private UUID transactionId;
    private UUID userId;
    private Integer riskScore;
    private String riskLevel;
    private String assessmentResult;
    private Instant assessedAt;
}
