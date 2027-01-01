package com.hostel.management.gateway;

import java.net.URI;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("eks")
public class EksRouteConfigurationValidator {
    public EksRouteConfigurationValidator(
            @Value("${IDENTITY_SERVICE_URL}") String identityServiceUrl,
            @Value("${RESERVATION_SERVICE_URL}") String reservationServiceUrl,
            @Value("${GUEST_SERVICE_URL}") String guestServiceUrl,
            @Value("${OPERATIONS_SERVICE_URL}") String operationsServiceUrl) {
        validateServiceUrl("IDENTITY_SERVICE_URL", identityServiceUrl);
        validateServiceUrl("RESERVATION_SERVICE_URL", reservationServiceUrl);
        validateServiceUrl("GUEST_SERVICE_URL", guestServiceUrl);
        validateServiceUrl("OPERATIONS_SERVICE_URL", operationsServiceUrl);
    }

    static void validateServiceUrl(String name, String value) {
        try {
            URI uri = URI.create(value);
            if (!("http".equals(uri.getScheme()) || "https".equals(uri.getScheme()))
                    || uri.getHost() == null) {
                throw new IllegalArgumentException();
            }
        } catch (IllegalArgumentException exception) {
            throw new IllegalStateException(name + " must be an absolute HTTP(S) URL.", exception);
        }
    }
}
