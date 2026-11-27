package com.apothecary.order.client.dto;

import java.math.BigDecimal;

public class MedicineDTO {

    private Long id;
    private String name;
    private String description;
    private String manufacturer;
    private String category;
    private Boolean prescriptionRequired;
    private BigDecimal price;
    private Integer stockQuantity;
    private String batchNumber;
    private String stockStatus;

    public MedicineDTO() {}

    public MedicineDTO(Long id, String name, String description, String manufacturer, String category,
                       Boolean prescriptionRequired, BigDecimal price, Integer stockQuantity,
                       String batchNumber, String stockStatus) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.manufacturer = manufacturer;
        this.category = category;
        this.prescriptionRequired = prescriptionRequired;
        this.price = price;
        this.stockQuantity = stockQuantity;
        this.batchNumber = batchNumber;
        this.stockStatus = stockStatus;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private String name;
        private String description;
        private String manufacturer;
        private String category;
        private Boolean prescriptionRequired;
        private BigDecimal price;
        private Integer stockQuantity;
        private String batchNumber;
        private String stockStatus;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder name(String name) { this.name = name; return this; }
        public Builder description(String description) { this.description = description; return this; }
        public Builder manufacturer(String manufacturer) { this.manufacturer = manufacturer; return this; }
        public Builder category(String category) { this.category = category; return this; }
        public Builder prescriptionRequired(Boolean prescriptionRequired) { this.prescriptionRequired = prescriptionRequired; return this; }
        public Builder price(BigDecimal price) { this.price = price; return this; }
        public Builder stockQuantity(Integer stockQuantity) { this.stockQuantity = stockQuantity; return this; }
        public Builder batchNumber(String batchNumber) { this.batchNumber = batchNumber; return this; }
        public Builder stockStatus(String stockStatus) { this.stockStatus = stockStatus; return this; }

        public MedicineDTO build() {
            return new MedicineDTO(id, name, description, manufacturer, category, prescriptionRequired,
                    price, stockQuantity, batchNumber, stockStatus);
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getManufacturer() { return manufacturer; }
    public void setManufacturer(String manufacturer) { this.manufacturer = manufacturer; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public Boolean getPrescriptionRequired() { return prescriptionRequired; }
    public void setPrescriptionRequired(Boolean prescriptionRequired) { this.prescriptionRequired = prescriptionRequired; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public Integer getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(Integer stockQuantity) { this.stockQuantity = stockQuantity; }

    public String getBatchNumber() { return batchNumber; }
    public void setBatchNumber(String batchNumber) { this.batchNumber = batchNumber; }

    public String getStockStatus() { return stockStatus; }
    public void setStockStatus(String stockStatus) { this.stockStatus = stockStatus; }
}
