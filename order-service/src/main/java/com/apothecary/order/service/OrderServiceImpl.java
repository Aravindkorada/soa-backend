package com.apothecary.order.service;

import com.apothecary.order.client.MedicineServiceClient;
import com.apothecary.order.client.dto.MedicineDTO;
import com.apothecary.order.client.dto.ReduceStockRequest;
import com.apothecary.order.dto.*;
import com.apothecary.order.entity.Order;
import com.apothecary.order.entity.OrderItem;
import com.apothecary.order.entity.OrderStatus;
import com.apothecary.order.entity.PaymentStatus;
import com.apothecary.order.exception.InsufficientStockException;
import com.apothecary.order.exception.InvalidOrderStateException;
import com.apothecary.order.exception.ResourceNotFoundException;
import com.apothecary.order.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl implements OrderService {

    private static final Logger logger = LoggerFactory.getLogger(OrderServiceImpl.class);

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private MedicineServiceClient medicineServiceClient;

    private static class CompensatingRecord {
        Long medicineId;
        Integer quantity;
        CompensatingRecord(Long medicineId, Integer quantity) {
            this.medicineId = medicineId;
            this.quantity = quantity;
        }
    }

    @Override
    @Transactional
    public OrderResponse placeOrder(Long userId, OrderRequest request) {
        logger.info("Initiating order placement for userId: {}, items count: {}", userId, request.getItems().size());

        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item");
        }

        // Idempotency check: prevent duplicate submissions from deducting stock multiple times
        if (request.getIdempotencyKey() != null && !request.getIdempotencyKey().isBlank()) {
            java.util.Optional<Order> existingOrder = orderRepository.findByIdempotencyKey(request.getIdempotencyKey().trim());
            if (existingOrder.isPresent()) {
                logger.info("Idempotent order submission detected for key: {}. Returning existing order ID: {}",
                        request.getIdempotencyKey(), existingOrder.get().getId());
                return mapToResponse(existingOrder.get());
            }
        }

        // 1. Fetch medicine snapshots and pre-verify stock
        List<MedicineDTO> medicineSnapshots = new ArrayList<>();
        for (OrderItemRequest itemReq : request.getItems()) {
            MedicineDTO med = medicineServiceClient.getMedicineById(itemReq.getMedicineId());
            if (med == null) {
                throw new ResourceNotFoundException("Medicine not found with ID: " + itemReq.getMedicineId());
            }
            if (med.getStockQuantity() < itemReq.getQuantity()) {
                throw new InsufficientStockException("Insufficient stock for medicine: " + med.getName() +
                        ". Requested: " + itemReq.getQuantity() + ", Available: " + med.getStockQuantity());
            }
            medicineSnapshots.add(med);
        }

        // 2. Safely perform atomic inventory reduction with compensating rollback mechanism
        List<CompensatingRecord> successfulReductions = new ArrayList<>();
        try {
            for (OrderItemRequest itemReq : request.getItems()) {
                medicineServiceClient.reduceStock(
                        itemReq.getMedicineId(),
                        new ReduceStockRequest(itemReq.getQuantity())
                );
                successfulReductions.add(new CompensatingRecord(itemReq.getMedicineId(), itemReq.getQuantity()));
            }
        } catch (Exception ex) {
            logger.error("Stock reduction failed. Rolling back previously reduced items: {}", ex.getMessage());
            for (CompensatingRecord record : successfulReductions) {
                try {
                    medicineServiceClient.restoreStock(record.medicineId, new ReduceStockRequest(record.quantity));
                } catch (Exception restoreEx) {
                    logger.error("Compensating rollback failed for medicine ID {}: {}", record.medicineId, restoreEx.getMessage());
                }
            }
            throw new InsufficientStockException("Order could not be fulfilled: Insufficient stock or inventory error.");
        }

        // 3. Build Order and OrderItems with historical price snapshots
        BigDecimal orderTotal = BigDecimal.ZERO;
        Order order = Order.builder()
                .userId(userId)
                .orderDate(LocalDateTime.now())
                .status(OrderStatus.CONFIRMED)
                .shippingAddress(request.getShippingAddress().trim())
                .paymentStatus(PaymentStatus.PAID)
                .idempotencyKey(request.getIdempotencyKey() != null && !request.getIdempotencyKey().isBlank() ? request.getIdempotencyKey().trim() : null)
                .items(new ArrayList<>())
                .build();

        for (int i = 0; i < request.getItems().size(); i++) {
            OrderItemRequest itemReq = request.getItems().get(i);
            MedicineDTO med = medicineSnapshots.get(i);

            BigDecimal subtotal = med.getPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            orderTotal = orderTotal.add(subtotal);

            OrderItem orderItem = OrderItem.builder()
                    .medicineId(med.getId())
                    .medicineName(med.getName())
                    .quantity(itemReq.getQuantity())
                    .unitPrice(med.getPrice())
                    .subtotal(subtotal)
                    .build();

            order.addItem(orderItem);
        }

        order.setTotalAmount(orderTotal);

        Order savedOrder = orderRepository.save(order);
        logger.info("Order successfully created and committed with ID: {}, total: {}", savedOrder.getId(), savedOrder.getTotalAmount());
        return mapToResponse(savedOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByUserId(Long userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersForUser(Long userId, String role) {
        if ("ADMIN".equalsIgnoreCase(role)) {
            return getAllOrders();
        }
        return getOrdersByUserId(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByCustomer(Long customerId, Long authenticatedUserId, String role) {
        if (!"ADMIN".equalsIgnoreCase(role) && (authenticatedUserId == null || !authenticatedUserId.equals(customerId))) {
            throw new AccessDeniedException("You do not have permission to view this customer's orders");
        }
        return getOrdersByUserId(customerId);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long orderId, Long userId, String role) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + orderId));

        if (!"ADMIN".equals(role) && !order.getUserId().equals(userId)) {
            throw new AccessDeniedException("You do not have permission to view this order");
        }

        return mapToResponse(order);
    }

    @Override
    @Transactional
    public OrderResponse cancelOrder(Long orderId, Long userId, String role) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + orderId));

        if (!"ADMIN".equals(role) && !order.getUserId().equals(userId)) {
            throw new AccessDeniedException("You do not have permission to cancel this order");
        }

        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new InvalidOrderStateException("Order is already cancelled");
        }

        if (order.getStatus() == OrderStatus.DELIVERED) {
            throw new InvalidOrderStateException("Delivered orders cannot be cancelled");
        }

        // Safely restore stock for each item
        logger.info("Restoring stock for cancelled order ID: {}", orderId);
        for (OrderItem item : order.getItems()) {
            try {
                medicineServiceClient.restoreStock(
                        item.getMedicineId(),
                        new ReduceStockRequest(item.getQuantity())
                );
            } catch (Exception ex) {
                logger.error("Failed to restore stock for medicine ID {}: {}", item.getMedicineId(), ex.getMessage());
            }
        }

        order.setStatus(OrderStatus.CANCELLED);
        Order updated = orderRepository.save(order);
        return mapToResponse(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public OrderResponse updateOrderStatus(Long orderId, OrderStatus status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + orderId));

        order.setStatus(status);
        Order updated = orderRepository.save(order);
        logger.info("Order ID {} status updated to {}", orderId, status);
        return mapToResponse(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderMetricsResponse getOrderMetrics() {
        long totalOrders = orderRepository.count();
        BigDecimal totalRevenue = orderRepository.calculateTotalActiveRevenue();
        long pending = orderRepository.countByStatus(OrderStatus.PLACED);
        long confirmed = orderRepository.countByStatus(OrderStatus.CONFIRMED);
        long processing = orderRepository.countByStatus(OrderStatus.PROCESSING);
        long shipped = orderRepository.countByStatus(OrderStatus.SHIPPED);
        long delivered = orderRepository.countByStatus(OrderStatus.DELIVERED);
        long cancelled = orderRepository.countByStatus(OrderStatus.CANCELLED);

        return OrderMetricsResponse.builder()
                .totalOrders(totalOrders)
                .totalRevenue(totalRevenue != null ? totalRevenue : BigDecimal.ZERO)
                .pendingOrders(pending)
                .confirmedOrders(confirmed)
                .processingOrders(processing)
                .shippedOrders(shipped)
                .deliveredOrders(delivered)
                .cancelledOrders(cancelled)
                .build();
    }

    private OrderResponse mapToResponse(Order order) {
        List<OrderItemResponse> itemResponses = order.getItems().stream()
                .map(item -> OrderItemResponse.builder()
                        .id(item.getId())
                        .medicineId(item.getMedicineId())
                        .medicineName(item.getMedicineName())
                        .quantity(item.getQuantity())
                        .unitPrice(item.getUnitPrice())
                        .subtotal(item.getSubtotal())
                        .build())
                .collect(Collectors.toList());

        return OrderResponse.builder()
                .id(order.getId())
                .userId(order.getUserId())
                .orderDate(order.getOrderDate())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus())
                .shippingAddress(order.getShippingAddress())
                .paymentStatus(order.getPaymentStatus())
                .items(itemResponses)
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }
}
