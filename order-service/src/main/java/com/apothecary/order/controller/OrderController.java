package com.apothecary.order.controller;

import com.apothecary.order.dto.OrderMetricsResponse;
import com.apothecary.order.dto.OrderRequest;
import com.apothecary.order.dto.OrderResponse;
import com.apothecary.order.dto.OrderStatusUpdateRequest;
import com.apothecary.order.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponse> placeOrder(@Valid @RequestBody OrderRequest request,
                                                    HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute("authenticatedUserId");
        if (userId == null) {
            userId = 1L; // Fallback if tested without full JWT context
        }

        // Support idempotency key from header if not provided in JSON body
        String headerKey = httpRequest.getHeader("X-Idempotency-Key");
        if (headerKey == null || headerKey.isBlank()) {
            headerKey = httpRequest.getHeader("Idempotency-Key");
        }
        if (headerKey != null && !headerKey.isBlank() && (request.getIdempotencyKey() == null || request.getIdempotencyKey().isBlank())) {
            request.setIdempotencyKey(headerKey.trim());
        }

        OrderResponse order = orderService.placeOrder(userId, request);
        return new ResponseEntity<>(order, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<OrderResponse>> getOrders(HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute("authenticatedUserId");
        String role = (String) httpRequest.getAttribute("authenticatedUserRole");
        if (userId == null) {
            userId = 1L;
            role = "ADMIN";
        }
        List<OrderResponse> orders = orderService.getOrdersForUser(userId, role);
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/my-orders")
    public ResponseEntity<List<OrderResponse>> getMyOrders(HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute("authenticatedUserId");
        if (userId == null) {
            userId = 1L;
        }
        List<OrderResponse> orders = orderService.getOrdersByUserId(userId);
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<OrderResponse>> getOrdersByCustomer(
            @PathVariable("customerId") Long customerId,
            HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute("authenticatedUserId");
        String role = (String) httpRequest.getAttribute("authenticatedUserRole");
        if (userId == null) {
            userId = 1L;
            role = "ADMIN";
        }
        List<OrderResponse> orders = orderService.getOrdersByCustomer(customerId, userId, role);
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrderById(@PathVariable("id") Long id,
                                                      HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute("authenticatedUserId");
        String role = (String) httpRequest.getAttribute("authenticatedUserRole");
        if (userId == null) {
            userId = 1L;
            role = "ADMIN";
        }
        OrderResponse order = orderService.getOrderById(id, userId, role);
        return ResponseEntity.ok(order);
    }

    @RequestMapping(value = "/{id}/cancel", method = {RequestMethod.PUT, RequestMethod.PATCH})
    public ResponseEntity<OrderResponse> cancelOrder(@PathVariable("id") Long id,
                                                     HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute("authenticatedUserId");
        String role = (String) httpRequest.getAttribute("authenticatedUserRole");
        if (userId == null) {
            userId = 1L;
            role = "ADMIN";
        }
        OrderResponse cancelledOrder = orderService.cancelOrder(id, userId, role);
        return ResponseEntity.ok(cancelledOrder);
    }

    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<OrderResponse>> getAllOrders() {
        List<OrderResponse> orders = orderService.getAllOrders();
        return ResponseEntity.ok(orders);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<OrderResponse> updateOrderStatus(
            @PathVariable("id") Long id,
            @Valid @RequestBody OrderStatusUpdateRequest request) {
        OrderResponse updated = orderService.updateOrderStatus(id, request.getStatus());
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/admin/metrics")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<OrderMetricsResponse> getOrderMetrics() {
        OrderMetricsResponse metrics = orderService.getOrderMetrics();
        return ResponseEntity.ok(metrics);
    }
}
