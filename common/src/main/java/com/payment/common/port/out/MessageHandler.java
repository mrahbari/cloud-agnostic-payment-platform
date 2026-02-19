package com.payment.common.port.out;

/**
 * Functional interface for handling messages.
 */
@FunctionalInterface
public interface MessageHandler {

    /**
     * Handle an incoming message.
     *
     * @param context the message context containing payload and metadata
     */
    void handle(MessageContext context);
}
