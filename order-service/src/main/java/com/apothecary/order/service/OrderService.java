package com.apothecary.order.service;

import com.apothecary.order.dto.OrderMetricsResponse;
import com.apothecary.order.dto.OrderRequest;
import com.apothecary.order.dto.OrderResponse;
import com.apothecary.order.entity.OrderStatus;

import java.util.List;

public interface OrderService {

    OrderResponse placeOrder(Long userId, OrderRequest request);

    List<OrderResponse> getOrdersByUserId(Long userId);

    List<OrderResponse> getOrdersForUser(Long userId, String role);

    List<OrderResponse> getOrdersByCustomer(Long customerId, Long authenticatedUserId, String role);

    OrderResponse getOrderById(Long orderId, Long userId, String role);

    OrderResponse cancelOrder(Long orderId, Long userId, String role);

    List<OrderResponse> getAllOrders();

    OrderResponse updateOrderStatus(Long orderId, OrderStatus status);

    OrderMetricsResponse getOrderMetrics();
}
