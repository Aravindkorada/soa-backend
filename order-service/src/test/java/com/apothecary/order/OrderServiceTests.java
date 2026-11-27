package com.apothecary.order;

import com.apothecary.order.client.MedicineServiceClient;
import com.apothecary.order.client.dto.MedicineDTO;
import com.apothecary.order.client.dto.ReduceStockRequest;
import com.apothecary.order.dto.OrderItemRequest;
import com.apothecary.order.dto.OrderRequest;
import com.apothecary.order.dto.OrderResponse;
import com.apothecary.order.entity.OrderStatus;
import com.apothecary.order.exception.InsufficientStockException;
import com.apothecary.order.exception.ResourceNotFoundException;
import com.apothecary.order.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@SpringBootTest
class OrderServiceTests {

    @Autowired
    private OrderService orderService;

    @MockBean
    private MedicineServiceClient medicineServiceClient;

    private MedicineDTO paracetamol;
    private MedicineDTO amoxicillin;

    @BeforeEach
    void setUp() {
        paracetamol = MedicineDTO.builder()
                .id(1L)
                .name("Paracetamol 500mg")
                .price(new BigDecimal("12.50"))
                .stockQuantity(10)
                .build();

        amoxicillin = MedicineDTO.builder()
                .id(2L)
                .name("Amoxicillin 250mg")
                .price(new BigDecimal("45.00"))
                .stockQuantity(20)
                .build();

        when(medicineServiceClient.getMedicineById(1L)).thenReturn(paracetamol);
        when(medicineServiceClient.getMedicineById(2L)).thenReturn(amoxicillin);
        when(medicineServiceClient.reduceStock(eq(1L), any(ReduceStockRequest.class))).thenReturn(paracetamol);
        when(medicineServiceClient.reduceStock(eq(2L), any(ReduceStockRequest.class))).thenReturn(amoxicillin);
        when(medicineServiceClient.restoreStock(any(), any())).thenReturn(paracetamol);
    }

    @Test
    void testSuccessfulOrderPlacement() {
        OrderRequest request = OrderRequest.builder()
                .shippingAddress("123 Health Ave, Medical District")
                .items(List.of(
                        OrderItemRequest.builder().medicineId(1L).quantity(2).build()
                ))
                .build();

        OrderResponse response = orderService.placeOrder(100L, request);

        assertNotNull(response);
        assertNotNull(response.getId());
        assertEquals(OrderStatus.CONFIRMED, response.getStatus());
        assertEquals(new BigDecimal("25.00"), response.getTotalAmount()); // 2 * 12.50
        assertEquals(1, response.getItems().size());
        assertEquals("Paracetamol 500mg", response.getItems().get(0).getMedicineName());
    }

    @Test
    void testMultipleItemOrder() {
        OrderRequest request = OrderRequest.builder()
                .shippingAddress("456 Care Blvd")
                .items(List.of(
                        OrderItemRequest.builder().medicineId(1L).quantity(2).build(), // 25.00
                        OrderItemRequest.builder().medicineId(2L).quantity(1).build()  // 45.00
                ))
                .build();

        OrderResponse response = orderService.placeOrder(101L, request);
        assertNotNull(response.getId());
        assertEquals(new BigDecimal("70.00"), response.getTotalAmount());
        assertEquals(2, response.getItems().size());
    }

    @Test
    void testInsufficientStockRejection() {
        OrderRequest request = OrderRequest.builder()
                .shippingAddress("789 Wellness St")
                .items(List.of(
                        OrderItemRequest.builder().medicineId(1L).quantity(15).build() // Requesting 15 when stock is 10
                ))
                .build();

        assertThrows(InsufficientStockException.class, () -> {
            orderService.placeOrder(102L, request);
        });
    }

    @Test
    void testInvalidMedicineRejection() {
        when(medicineServiceClient.getMedicineById(999L)).thenReturn(null);

        OrderRequest request = OrderRequest.builder()
                .shippingAddress("Unknown Lane")
                .items(List.of(
                        OrderItemRequest.builder().medicineId(999L).quantity(1).build()
                ))
                .build();

        assertThrows(ResourceNotFoundException.class, () -> {
            orderService.placeOrder(103L, request);
        });
    }

    @Test
    void testOrderHistoryRetrieval() {
        OrderRequest request = OrderRequest.builder()
                .shippingAddress("123 User St")
                .items(List.of(
                        OrderItemRequest.builder().medicineId(1L).quantity(1).build()
                ))
                .build();

        orderService.placeOrder(200L, request);
        List<OrderResponse> userOrders = orderService.getOrdersByUserId(200L);

        assertFalse(userOrders.isEmpty());
        assertEquals(200L, userOrders.get(0).getUserId());
    }

    @Test
    void testOrderCancellation() {
        OrderRequest request = OrderRequest.builder()
                .shippingAddress("Cancel Ave")
                .items(List.of(
                        OrderItemRequest.builder().medicineId(1L).quantity(1).build()
                ))
                .build();

        OrderResponse placed = orderService.placeOrder(300L, request);
        OrderResponse cancelled = orderService.cancelOrder(placed.getId(), 300L, "CUSTOMER");

        assertEquals(OrderStatus.CANCELLED, cancelled.getStatus());
    }

    @Test
    void testAdminOrderStatusUpdate() {
        OrderRequest request = OrderRequest.builder()
                .shippingAddress("Ship Lane")
                .items(List.of(
                        OrderItemRequest.builder().medicineId(1L).quantity(1).build()
                ))
                .build();

        OrderResponse placed = orderService.placeOrder(400L, request);
        OrderResponse updated = orderService.updateOrderStatus(placed.getId(), OrderStatus.SHIPPED);

        assertEquals(OrderStatus.SHIPPED, updated.getStatus());
    }
}
