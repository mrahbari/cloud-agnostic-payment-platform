package com.payment.risk.repository;

import com.payment.risk.domain.RiskAssessment;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RiskAssessmentRepository {
    RiskAssessment save(RiskAssessment assessment);
    Optional<RiskAssessment> findById(UUID id);
    List<RiskAssessment> findByTransactionId(UUID transactionId);
    List<RiskAssessment> findByUserId(UUID userId);
}
