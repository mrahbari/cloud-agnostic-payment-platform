package com.payment.risk.service;

import com.payment.common.event.FraudDetectedEvent;
import com.payment.risk.service.RiskUseCase;
import com.payment.risk.repository.DomainEventPublisher;
import com.payment.risk.domain.RiskAssessment;
import com.payment.risk.repository.RiskAssessmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class RiskApplicationService implements RiskUseCase {

    private final RiskAssessmentRepository riskAssessmentRepository;
    private final DomainEventPublisher domainEventPublisher;

    @Override
    public RiskAssessment assessTransaction(UUID transactionId, UUID userId,
                                            Integer riskScore, String assessedBy) {
        log.info("Assessing transaction {} for user {} with risk score {}", 
                transactionId, userId, riskScore);

        RiskAssessment.RiskLevel riskLevel = calculateRiskLevel(riskScore);
        RiskAssessment.AssessmentResult result = calculateAssessmentResult(riskLevel);

        RiskAssessment assessment = RiskAssessment.builder()
                .transactionId(transactionId)
                .userId(userId)
                .riskScore(riskScore)
                .riskLevel(riskLevel)
                .assessmentResult(result)
                .assessedBy(assessedBy)
                .build();

        RiskAssessment saved = riskAssessmentRepository.save(assessment);

        if (riskLevel == RiskAssessment.RiskLevel.HIGH || 
            riskLevel == RiskAssessment.RiskLevel.CRITICAL) {
            publishFraudEvent(transactionId, userId, riskScore, result);
        }

        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<RiskAssessment> getAssessmentById(UUID id) {
        return riskAssessmentRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RiskAssessment> getAssessmentsByTransactionId(UUID transactionId) {
        return riskAssessmentRepository.findByTransactionId(transactionId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RiskAssessment> getAssessmentsByUserId(UUID userId) {
        return riskAssessmentRepository.findByUserId(userId);
    }

    private RiskAssessment.RiskLevel calculateRiskLevel(Integer riskScore) {
        if (riskScore >= 80) return RiskAssessment.RiskLevel.CRITICAL;
        if (riskScore >= 60) return RiskAssessment.RiskLevel.HIGH;
        if (riskScore >= 40) return RiskAssessment.RiskLevel.MEDIUM;
        return RiskAssessment.RiskLevel.LOW;
    }

    private RiskAssessment.AssessmentResult calculateAssessmentResult(RiskAssessment.RiskLevel level) {
        return switch (level) {
            case CRITICAL, HIGH -> RiskAssessment.AssessmentResult.BLOCKED;
            case MEDIUM -> RiskAssessment.AssessmentResult.REVIEW;
            case LOW -> RiskAssessment.AssessmentResult.APPROVED;
        };
    }

    private void publishFraudEvent(UUID transactionId, UUID userId, Integer riskScore,
                                   RiskAssessment.AssessmentResult result) {
        var event = new FraudDetectedEvent(
                transactionId.toString(),
                userId.toString(),
                FraudDetectedEvent.FraudRule.BEHAVIORAL_ANALYSIS,
                riskScore,
                "Risk score threshold exceeded",
                result == RiskAssessment.AssessmentResult.BLOCKED ? 
                    FraudDetectedEvent.Action.BLOCK : FraudDetectedEvent.Action.FLAG_FOR_REVIEW
        );
        domainEventPublisher.publish(event);
    }
}
