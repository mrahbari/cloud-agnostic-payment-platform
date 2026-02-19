package com.payment.risk.service;

import com.payment.risk.domain.RiskAssessment;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RiskUseCase {
    RiskAssessment assessTransaction(UUID transactionId, UUID userId, Integer riskScore, String assessedBy);
    Optional<RiskAssessment> getAssessmentById(UUID id);
    List<RiskAssessment> getAssessmentsByTransactionId(UUID transactionId);
    List<RiskAssessment> getAssessmentsByUserId(UUID userId);
}
