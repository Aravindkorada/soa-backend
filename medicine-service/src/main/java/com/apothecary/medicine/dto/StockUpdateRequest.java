package com.apothecary.medicine.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public class StockUpdateRequest {

    @NotNull(message = "Stock quantity is required")
    @PositiveOrZero(message = "Stock quantity cannot be negative")
    private Integer stockQuantity;

    public StockUpdateRequest() {}

    public StockUpdateRequest(Integer stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Integer stockQuantity;

        public Builder stockQuantity(Integer stockQuantity) {
            this.stockQuantity = stockQuantity;
            return this;
        }

        public StockUpdateRequest build() {
            return new StockUpdateRequest(stockQuantity);
        }
    }

    public Integer getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(Integer stockQuantity) { this.stockQuantity = stockQuantity; }
}
