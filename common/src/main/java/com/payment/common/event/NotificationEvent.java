package com.payment.common.event;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Map;

@Data
@EqualsAndHashCode(callSuper = true)
public class NotificationEvent extends DomainEvent {
    private NotificationType type;
    private String recipient;
    private String subject;
    private String template;
    private Map<String, Object> data;
    private NotificationChannel channel;
    private Integer priority;

    public NotificationEvent() { super(); }

    public NotificationEvent(NotificationType type, String recipient,
                             String subject, String template,
                             Map<String, Object> data,
                             NotificationChannel channel,
                             Integer priority) {
        super("NOTIFICATION", recipient, "Notification", "notification-service");
        this.type = type;
        this.recipient = recipient;
        this.subject = subject;
        this.template = template;
        this.data = data;
        this.channel = channel;
        this.priority = priority;
    }

    public enum NotificationType {
        PAYMENT_RECEIVED,
        PAYMENT_SENT,
        PAYMENT_FAILED,
        REFUND_PROCESSED,
        ACCOUNT_VERIFIED,
        SECURITY_ALERT,
        STATEMENT_READY
    }

    public enum NotificationChannel {
        EMAIL,
        SMS,
        WEBHOOK,
        PUSH
    }
}
