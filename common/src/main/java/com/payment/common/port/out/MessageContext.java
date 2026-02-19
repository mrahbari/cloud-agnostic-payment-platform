package com.payment.common.port.out;

import java.util.Map;

/**
 * Context for message handling, containing the message payload and metadata.
 */
public class MessageContext {

    private final Object message;
    private final Map<String, String> headers;
    private final String topic;
    private final String key;

    public MessageContext(Object message, Map<String, String> headers, String topic, String key) {
        this.message = message;
        this.headers = headers;
        this.topic = topic;
        this.key = key;
    }

    public MessageContext(Object message, String topic) {
        this(message, Map.of(), topic, null);
    }

    public Object getMessage() {
        return message;
    }

    public Map<String, String> getHeaders() {
        return headers;
    }

    public String getTopic() {
        return topic;
    }

    public String getKey() {
        return key;
    }

    @SuppressWarnings("unchecked")
    public <T> T getMessage(Class<T> type) {
        if (type.isInstance(message)) {
            return (T) message;
        }
        throw new ClassCastException("Message cannot be cast to " + type.getName());
    }
}
