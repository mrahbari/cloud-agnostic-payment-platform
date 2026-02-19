package com.payment.common.event;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class UserCreatedEvent extends DomainEvent {
    private String userId;
    private String email;
    private String firstName;
    private String lastName;

    public UserCreatedEvent() { super(); }

    public UserCreatedEvent(String userId, String email,
                            String firstName, String lastName) {
        super("USER_CREATED", userId, "User", "identity-service");
        this.userId = userId;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
    }
}
