package com.payment.risk.repository;

import com.payment.risk.domain.RiskAssessment;
import com.payment.risk.repository.RiskAssessmentRepository;
import com.payment.risk.repository.RiskAssessmentJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class RiskAssessmentRepositoryImpl implements RiskAssessmentRepository {
    private final RiskAssessmentJpaRepository jpaRepository;
    @Override public RiskAssessment save(RiskAssessment assessment) { return jpaRepository.save(assessment); }
    @Override public Optional<RiskAssessment> findById(UUID id) { return jpaRepository.findById(id); }
    @Override public List<RiskAssessment> findByTransactionId(UUID transactionId) { return jpaRepository.findByTransactionId(transactionId); }
    @Override public List<RiskAssessment> findByUserId(UUID userId) { return jpaRepository.findByUserId(userId); }
}
