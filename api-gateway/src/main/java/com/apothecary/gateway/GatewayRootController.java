package com.apothecary.gateway;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/")
public class GatewayRootController {

    @RequestMapping(method = {
            RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT,
            RequestMethod.DELETE, RequestMethod.PATCH, RequestMethod.OPTIONS, RequestMethod.HEAD
    })
    public ResponseEntity<Map<String, Object>> root() {
        Map<String, Object> info = new HashMap<>();
        info.put("service", "API Gateway");
        info.put("status", "UP");
        info.put("version", "1.0.0");

        Map<String, String> routes = new HashMap<>();
        routes.put("login", "POST /api/users/login (Body: {\"email\":\"admin@apothecary.com\",\"password\":\"Admin@123\"})");
        routes.put("register", "POST /api/users/register (Body: {\"name\":\"...\",\"email\":\"...\",\"password\":\"...\",\"phone\":\"...\"})");
        routes.put("medicines", "GET /api/medicines");
        routes.put("searchMedicines", "GET /api/medicines/search?query=paracetamol");
        routes.put("orders", "GET /api/orders/my-orders (Requires Bearer Token)");
        routes.put("createOrder", "POST /api/orders (Requires Bearer Token)");
        info.put("availableRoutes", routes);
        info.put("note", "You are at the Gateway Root. Use the route paths above to invoke microservices.");

        return ResponseEntity.ok(info);
    }
}
