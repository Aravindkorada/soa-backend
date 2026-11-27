package com.apothecary.medicine.dto;

public class StockResponse {

    private Long medicineId;
    private String medicineName;
    private Integer stockQuantity;
    private String stockStatus;

    public StockResponse() {}

    public StockResponse(Long medicineId, String medicineName, Integer stockQuantity, String stockStatus) {
        this.medicineId = medicineId;
        this.medicineName = medicineName;
        this.stockQuantity = stockQuantity;
        this.stockStatus = stockStatus;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long medicineId;
        private String medicineName;
        private Integer stockQuantity;
        private String stockStatus;

        public Builder medicineId(Long medicineId) { this.medicineId = medicineId; return this; }
        public Builder medicineName(String medicineName) { this.medicineName = medicineName; return this; }
        public Builder stockQuantity(Integer stockQuantity) { this.stockQuantity = stockQuantity; return this; }
        public Builder stockStatus(String stockStatus) { this.stockStatus = stockStatus; return this; }

        public StockResponse build() {
            return new StockResponse(medicineId, medicineName, stockQuantity, stockStatus);
        }
    }

    public Long getMedicineId() { return medicineId; }
    public void setMedicineId(Long medicineId) { this.medicineId = medicineId; }

    public String getMedicineName() { return medicineName; }
    public void setMedicineName(String medicineName) { this.medicineName = medicineName; }

    public Integer getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(Integer stockQuantity) { this.stockQuantity = stockQuantity; }

    public String getStockStatus() { return stockStatus; }
    public void setStockStatus(String stockStatus) { this.stockStatus = stockStatus; }
}
