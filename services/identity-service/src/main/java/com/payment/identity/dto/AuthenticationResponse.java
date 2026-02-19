package com.payment.identity.dto;

import lombok.Builder;
import lombok.Data;

/**
 * Response DTO for authentication.
 */
@Data
@Builder
public class AuthenticationResponse {

    private String accessToken;
    private String tokenType;
    private Long expiresIn;
    private String userId;
    private String email;
}
