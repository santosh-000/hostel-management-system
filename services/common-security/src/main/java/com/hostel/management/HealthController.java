package com.hostel.management;

import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {
    private final String serviceName;

    public HealthController(@Value("${spring.application.name:hostel-service}") String serviceName) {
        this.serviceName = serviceName;
    }

    @GetMapping("/api/health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "service", serviceName);
    }
}
