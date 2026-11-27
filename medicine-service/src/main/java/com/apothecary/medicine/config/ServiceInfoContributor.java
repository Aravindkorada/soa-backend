package com.apothecary.medicine.config;

import org.springframework.boot.actuate.info.Info;
import org.springframework.boot.actuate.info.InfoContributor;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class ServiceInfoContributor implements InfoContributor {

    @Override
    public void contribute(Info.Builder builder) {
        builder.withDetail("status", "UP")
               .withDetail("service", "Medicine Service")
               .withDetail("version", "1.0.0")
               .withDetail("port", 8082);

        Map<String, String> endpoints = new HashMap<>();
        endpoints.put("medicines", "GET /api/medicines");
        endpoints.put("search", "GET /api/medicines/search?name={name}");
        endpoints.put("health", "GET /actuator/health");
        builder.withDetail("endpoints", endpoints);
    }
}
