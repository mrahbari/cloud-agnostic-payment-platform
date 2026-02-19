package com.payment.identity.domain;

/**
 * KYC (Know Your Customer) verification levels.
 */
public enum KycLevel {
    NONE,           // No KYC performed
    BASIC,          // Basic identity verification (email, phone)
    INTERMEDIATE,   // Government ID verification
    ADVANCED        // Full KYC with address proof and source of funds
}
