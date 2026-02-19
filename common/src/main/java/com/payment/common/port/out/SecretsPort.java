package com.payment.common.port.out;

import java.util.Optional;

/**
 * Port for secrets management across different cloud providers.
 * Implementations handle AWS Secrets Manager, GCP Secret Manager, Azure Key Vault, or local secrets.
 */
public interface SecretsPort {

    /**
     * Retrieve a secret value by name.
     *
     * @param secretName the name of the secret to retrieve
     * @return Optional containing the secret value if found
     */
    Optional<String> getSecret(String secretName);

    /**
     * Retrieve a secret and deserialize as JSON.
     *
     * @param secretName the name of the secret to retrieve
     * @param type the target type for deserialization
     * @param <T> the target type
     * @return Optional containing the deserialized secret if found
     */
    <T> Optional<T> getSecret(String secretName, Class<T> type);

    /**
     * Check if a secret exists.
     *
     * @param secretName the name of the secret to check
     * @return true if the secret exists, false otherwise
     */
    boolean exists(String secretName);

    /**
     * Refresh a cached secret (optional operation for providers with caching).
     *
     * @param secretName the name of the secret to refresh
     */
    default void refresh(String secretName) {
        // No-op by default, implemented by adapters that support caching
    }
}
