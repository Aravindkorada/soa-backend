package com.apothecary.user.config;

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
               .withDetail("service", "User Service")
               .withDetail("version", "1.0.0")
               .withDetail("port", 8081);

        Map<String, String> endpoints = new HashMap<>();
        endpoints.put("login", "POST /api/users/login");
        endpoints.put("register", "POST /api/users/register");
        endpoints.put("health", "GET /actuator/health");
        builder.withDetail("endpoints", endpoints);
    }
}
