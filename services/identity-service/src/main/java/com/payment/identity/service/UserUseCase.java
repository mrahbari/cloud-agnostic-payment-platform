package com.payment.identity.service;

import com.payment.identity.domain.KycLevel;
import com.payment.identity.domain.User;

import java.util.Optional;
import java.util.UUID;

/**
 * User use case interface (Inbound Port).
 */
public interface UserUseCase {
    
    User registerUser(String email, String password, String firstName, String lastName, String phoneNumber);
    
    User authenticate(String email, String password);
    
    Optional<User> getUserById(UUID userId);
    
    Optional<User> getUserByEmail(String email);
    
    User verifyKyc(UUID userId, KycLevel kycLevel, String verifiedBy);
    
    User suspendUser(UUID userId, String reason);
    
    User activateUser(UUID userId);
}
