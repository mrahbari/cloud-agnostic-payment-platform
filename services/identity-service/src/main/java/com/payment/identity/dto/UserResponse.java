package com.payment.identity.dto;

import com.payment.identity.domain.KycLevel;
import com.payment.identity.domain.UserStatus;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

/**
 * Response DTO for user data.
 */
@Data
@Builder
public class UserResponse {

    private UUID id;
    private String email;
    private String firstName;
    private String lastName;
    private String phoneNumber;
    private UserStatus status;
    private KycLevel kycLevel;
    private Instant kycVerifiedAt;
    private Instant createdAt;

    public String getFullName() {
        if (firstName != null && lastName != null) {
            return firstName + " " + lastName;
        }
        return firstName != null ? firstName : email;
    }
}
