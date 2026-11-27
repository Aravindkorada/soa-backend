package com.apothecary.user.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/")
public class RootController {

    @RequestMapping(method = {RequestMethod.GET, RequestMethod.POST})
    public ResponseEntity<Map<String, Object>> root() {
        Map<String, Object> info = new HashMap<>();
        info.put("service", "User Service");
        info.put("status", "UP");
        info.put("version", "1.0.0");

        Map<String, String> endpoints = new HashMap<>();
        endpoints.put("login", "POST /api/users/login (Body: {\"email\":\"admin@apothecary.com\",\"password\":\"Admin@123\"})");
        endpoints.put("register", "POST /api/users/register (Body: {\"name\":\"...\",\"email\":\"...\",\"password\":\"...\",\"phone\":\"...\"})");
        endpoints.put("profile", "GET /api/users/profile (Requires Authorization Header)");
        endpoints.put("allUsers", "GET /api/users (Requires ADMIN Authorization Header)");
        endpoints.put("health", "GET /actuator/health");
        info.put("availableEndpoints", endpoints);

        return ResponseEntity.ok(info);
    }
}
