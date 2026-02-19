package com.payment.common.event;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class UserVerifiedEvent extends DomainEvent {
    private String userId;
    private KycLevel kycLevel;
    private String verifiedBy;

    public UserVerifiedEvent() { super(); }

    public UserVerifiedEvent(String userId, KycLevel kycLevel, String verifiedBy) {
        super("USER_VERIFIED", userId, "User", "identity-service");
        this.userId = userId;
        this.kycLevel = kycLevel;
        this.verifiedBy = verifiedBy;
    }

    public enum KycLevel {
        BASIC,
        INTERMEDIATE,
        ADVANCED
    }
}
