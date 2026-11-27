package com.apothecary.order.dto;

import java.math.BigDecimal;

public class OrderMetricsResponse {

    private long totalOrders;
    private BigDecimal totalRevenue;
    private long pendingOrders;
    private long confirmedOrders;
    private long processingOrders;
    private long shippedOrders;
    private long deliveredOrders;
    private long cancelledOrders;

    public OrderMetricsResponse() {}

    public OrderMetricsResponse(long totalOrders, BigDecimal totalRevenue, long pendingOrders,
                                long confirmedOrders, long processingOrders, long shippedOrders,
                                long deliveredOrders, long cancelledOrders) {
        this.totalOrders = totalOrders;
        this.totalRevenue = totalRevenue;
        this.pendingOrders = pendingOrders;
        this.confirmedOrders = confirmedOrders;
        this.processingOrders = processingOrders;
        this.shippedOrders = shippedOrders;
        this.deliveredOrders = deliveredOrders;
        this.cancelledOrders = cancelledOrders;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private long totalOrders;
        private BigDecimal totalRevenue;
        private long pendingOrders;
        private long confirmedOrders;
        private long processingOrders;
        private long shippedOrders;
        private long deliveredOrders;
        private long cancelledOrders;

        public Builder totalOrders(long totalOrders) { this.totalOrders = totalOrders; return this; }
        public Builder totalRevenue(BigDecimal totalRevenue) { this.totalRevenue = totalRevenue; return this; }
        public Builder pendingOrders(long pendingOrders) { this.pendingOrders = pendingOrders; return this; }
        public Builder confirmedOrders(long confirmedOrders) { this.confirmedOrders = confirmedOrders; return this; }
        public Builder processingOrders(long processingOrders) { this.processingOrders = processingOrders; return this; }
        public Builder shippedOrders(long shippedOrders) { this.shippedOrders = shippedOrders; return this; }
        public Builder deliveredOrders(long deliveredOrders) { this.deliveredOrders = deliveredOrders; return this; }
        public Builder cancelledOrders(long cancelledOrders) { this.cancelledOrders = cancelledOrders; return this; }

        public OrderMetricsResponse build() {
            return new OrderMetricsResponse(totalOrders, totalRevenue, pendingOrders,
                    confirmedOrders, processingOrders, shippedOrders, deliveredOrders, cancelledOrders);
        }
    }

    public long getTotalOrders() { return totalOrders; }
    public void setTotalOrders(long totalOrders) { this.totalOrders = totalOrders; }

    public BigDecimal getTotalRevenue() { return totalRevenue; }
    public void setTotalRevenue(BigDecimal totalRevenue) { this.totalRevenue = totalRevenue; }

    public long getPendingOrders() { return pendingOrders; }
    public void setPendingOrders(long pendingOrders) { this.pendingOrders = pendingOrders; }

    public long getConfirmedOrders() { return confirmedOrders; }
    public void setConfirmedOrders(long confirmedOrders) { this.confirmedOrders = confirmedOrders; }

    public long getProcessingOrders() { return processingOrders; }
    public void setProcessingOrders(long processingOrders) { this.processingOrders = processingOrders; }

    public long getShippedOrders() { return shippedOrders; }
    public void setShippedOrders(long shippedOrders) { this.shippedOrders = shippedOrders; }

    public long getDeliveredOrders() { return deliveredOrders; }
    public void setDeliveredOrders(long deliveredOrders) { this.deliveredOrders = deliveredOrders; }

    public long getCancelledOrders() { return cancelledOrders; }
    public void setCancelledOrders(long cancelledOrders) { this.cancelledOrders = cancelledOrders; }
}
