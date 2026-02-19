package com.payment.identity.api;

import com.payment.common.dto.ApiResponse;
import com.payment.common.dto.PaginatedResponse;
import com.payment.identity.dto.RegisterUserRequest;
import com.payment.identity.dto.AuthenticationRequest;
import com.payment.identity.dto.AuthenticationResponse;
import com.payment.identity.dto.UserResponse;
import com.payment.identity.service.UserUseCase;
import com.payment.identity.domain.KycLevel;
import com.payment.identity.domain.UserStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST Controller for user management.
 */
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserUseCase userUseCase;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponse>> registerUser(
            @Valid @RequestBody RegisterUserRequest request) {
        UserResponse response = mapToResponse(userUseCase.registerUser(
                request.getEmail(),
                request.getPassword(),
                request.getFirstName(),
                request.getLastName(),
                request.getPhoneNumber()
        ));
        return ResponseEntity.ok(ApiResponse.success("User registered successfully", response));
    }

    @PostMapping("/authenticate")
    public ResponseEntity<ApiResponse<AuthenticationResponse>> authenticate(
            @Valid @RequestBody AuthenticationRequest request) {
        // Authentication logic needs JWT token generation
        return ResponseEntity.ok(ApiResponse.error("Use /authenticate endpoint from security module"));
    }

    @GetMapping("/{userId}")
    @PreAuthorize("hasRole('ADMIN') or @userSecurity.isCurrentUser(#userId)")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(
            @PathVariable UUID userId) {
        UserResponse response = userUseCase.getUserById(userId)
                .map(this::mapToResponse)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/email/{email}")
    @PreAuthorize("hasRole('ADMIN') or @userSecurity.isCurrentUserByEmail(#email)")
    public ResponseEntity<ApiResponse<UserResponse>> getUserByEmail(
            @PathVariable String email) {
        UserResponse response = userUseCase.getUserByEmail(email)
                .map(this::mapToResponse)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PaginatedResponse<UserResponse>>> getUsersByStatus(
            @RequestParam(required = false) UserStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        // Pagination requires additional repository methods
        return ResponseEntity.ok(ApiResponse.error("Pagination not implemented"));
    }

    @PostMapping("/{userId}/kyc/verify")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserResponse>> verifyKyc(
            @PathVariable UUID userId,
            @RequestParam KycLevel kycLevel,
            @RequestParam(required = false, defaultValue = "system") String verifiedBy) {
        UserResponse response = mapToResponse(userUseCase.verifyKyc(userId, kycLevel, verifiedBy));
        return ResponseEntity.ok(ApiResponse.success("KYC verified successfully", response));
    }

    @PostMapping("/{userId}/suspend")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserResponse>> suspendUser(
            @PathVariable UUID userId,
            @RequestParam String reason) {
        UserResponse response = mapToResponse(userUseCase.suspendUser(userId, reason));
        return ResponseEntity.ok(ApiResponse.success("User suspended", response));
    }

    @PostMapping("/{userId}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserResponse>> activateUser(
            @PathVariable UUID userId) {
        UserResponse response = mapToResponse(userUseCase.activateUser(userId));
        return ResponseEntity.ok(ApiResponse.success("User activated", response));
    }

    private UserResponse mapToResponse(com.payment.identity.domain.User user) {
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .phoneNumber(user.getPhoneNumber())
                .status(user.getStatus())
                .kycLevel(user.getKycLevel())
                .kycVerifiedAt(user.getKycVerifiedAt())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
