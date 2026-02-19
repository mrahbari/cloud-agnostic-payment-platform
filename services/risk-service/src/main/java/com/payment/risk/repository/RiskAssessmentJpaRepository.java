package com.payment.risk.repository;

import com.payment.risk.domain.RiskAssessment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface RiskAssessmentJpaRepository extends JpaRepository<RiskAssessment, UUID> {
    List<RiskAssessment> findByTransactionId(UUID transactionId);
    List<RiskAssessment> findByUserId(UUID userId);
}
