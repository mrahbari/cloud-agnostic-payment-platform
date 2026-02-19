package com.payment.adapter.local;

import com.payment.common.port.out.SecretsPort;
import com.payment.adapter.local.secrets.LocalSecretsAdapter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for LocalSecretsAdapter.
 */
@SpringBootTest
@ActiveProfiles("local")
class LocalSecretsAdapterTest {

    @Autowired
    private SecretsPort secretsPort;

    @BeforeEach
    void setUp() {
        if (secretsPort instanceof LocalSecretsAdapter) {
            ((LocalSecretsAdapter) secretsPort).addSecret("test.secret", "test-value");
            ((LocalSecretsAdapter) secretsPort).addSecret("test.json", "{\"key\":\"value\"}");
        }
    }

    @Test
    void shouldGetSecret() {
        Optional<String> secret = secretsPort.getSecret("test.secret");
        assertTrue(secret.isPresent());
        assertEquals("test-value", secret.get());
    }

    @Test
    void shouldReturnEmptyForNonExistentSecret() {
        Optional<String> secret = secretsPort.getSecret("non.existent.secret");
        assertFalse(secret.isPresent());
    }

    @Test
    void shouldCheckIfSecretExists() {
        assertTrue(secretsPort.exists("test.secret"));
        assertFalse(secretsPort.exists("non.existent.secret"));
    }

    @Test
    void shouldGetSecretAsJson() {
        Optional<TestConfig> config = secretsPort.getSecret("test.json", TestConfig.class);
        assertTrue(config.isPresent());
        assertEquals("value", config.get().key);
    }

    private static class TestConfig {
        public String key;
    }
}
