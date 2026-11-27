package com.apothecary.order.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class OrderItemRequest {

    @NotNull(message = "Medicine ID is required")
    private Long medicineId;

    @NotNull(message = "Quantity is required")
    @Positive(message = "Quantity must be greater than zero")
    private Integer quantity;

    public OrderItemRequest() {}

    public OrderItemRequest(Long medicineId, Integer quantity) {
        this.medicineId = medicineId;
        this.quantity = quantity;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long medicineId;
        private Integer quantity;

        public Builder medicineId(Long medicineId) { this.medicineId = medicineId; return this; }
        public Builder quantity(Integer quantity) { this.quantity = quantity; return this; }

        public OrderItemRequest build() {
            return new OrderItemRequest(medicineId, quantity);
        }
    }

    public Long getMedicineId() { return medicineId; }
    public void setMedicineId(Long medicineId) { this.medicineId = medicineId; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
}
