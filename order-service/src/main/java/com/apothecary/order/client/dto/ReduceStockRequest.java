package com.apothecary.order.client.dto;

public class ReduceStockRequest {

    private Integer quantity;

    public ReduceStockRequest() {}

    public ReduceStockRequest(Integer quantity) {
        this.quantity = quantity;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Integer quantity;

        public Builder quantity(Integer quantity) {
            this.quantity = quantity;
            return this;
        }

        public ReduceStockRequest build() {
            return new ReduceStockRequest(quantity);
        }
    }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
}
