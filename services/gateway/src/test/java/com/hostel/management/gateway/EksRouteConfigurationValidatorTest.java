package com.hostel.management.gateway;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class EksRouteConfigurationValidatorTest {
    @Test
    void acceptsKubernetesServiceUrls() {
        assertDoesNotThrow(() ->
                EksRouteConfigurationValidator.validateServiceUrl("IDENTITY_SERVICE_URL", "http://identity:8081"));
    }

    @Test
    void rejectsNonAbsoluteServiceUrls() {
        assertThrows(
                IllegalStateException.class,
                () -> EksRouteConfigurationValidator.validateServiceUrl("IDENTITY_SERVICE_URL", "identity:8081"));
    }
}
