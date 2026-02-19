package com.payment.risk.api;

import com.payment.common.dto.ApiResponse;
import com.payment.risk.dto.RiskAssessmentResponse;
import com.payment.risk.service.RiskUseCase;
import com.payment.risk.domain.RiskAssessment;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/risk")
@RequiredArgsConstructor
public class RiskController {

    private final RiskUseCase riskUseCase;

    @PostMapping("/assess")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<RiskAssessmentResponse>> assessTransaction(
            @RequestParam UUID transactionId,
            @RequestParam UUID userId,
            @RequestParam Integer riskScore) {
        
        RiskAssessment assessment = riskUseCase.assessTransaction(
                transactionId, userId, riskScore, "system");
        
        return ResponseEntity.ok(ApiResponse.success("Risk assessment completed", 
                mapToResponse(assessment)));
    }

    private RiskAssessmentResponse mapToResponse(RiskAssessment assessment) {
        return RiskAssessmentResponse.builder()
                .id(assessment.getId())
                .transactionId(assessment.getTransactionId())
                .userId(assessment.getUserId())
                .riskScore(assessment.getRiskScore())
                .riskLevel(assessment.getRiskLevel().name())
                .assessmentResult(assessment.getAssessmentResult().name())
                .assessedAt(assessment.getAssessedAt())
                .build();
    }
}
