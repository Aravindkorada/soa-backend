package com.apothecary.gateway;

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
               .withDetail("service", "API Gateway")
               .withDetail("version", "1.0.0")
               .withDetail("port", 8080);

        Map<String, String> endpoints = new HashMap<>();
        endpoints.put("userRoutes", "/api/users/** -> USER-SERVICE (8081)");
        endpoints.put("medicineRoutes", "/api/medicines/** -> MEDICINE-SERVICE (8082)");
        endpoints.put("orderRoutes", "/api/orders/** -> ORDER-SERVICE (8083)");
        endpoints.put("health", "GET /actuator/health");
        builder.withDetail("routes", endpoints);
    }
}
