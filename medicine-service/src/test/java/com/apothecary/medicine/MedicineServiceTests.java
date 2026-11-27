package com.apothecary.medicine;

import com.apothecary.medicine.dto.MedicineRequest;
import com.apothecary.medicine.dto.MedicineResponse;
import com.apothecary.medicine.exception.InsufficientStockException;
import com.apothecary.medicine.service.MedicineService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class MedicineServiceTests {

    @Autowired
    private MedicineService medicineService;

    @Test
    void testCreateAndRetrieveMedicine() {
        MedicineRequest request = MedicineRequest.builder()
                .name("Test Drug 500mg")
                .description("Test description")
                .manufacturer("Test Pharma")
                .category("TestCategory")
                .prescriptionRequired(false)
                .price(new BigDecimal("15.50"))
                .stockQuantity(100)
                .expiryDate(LocalDate.now().plusYears(1))
                .batchNumber("TEST-BATCH-" + System.currentTimeMillis())
                .build();

        MedicineResponse created = medicineService.createMedicine(request);
        assertNotNull(created.getId());
        assertEquals("Test Drug 500mg", created.getName());
        assertEquals("IN_STOCK", created.getStockStatus());

        MedicineResponse fetched = medicineService.getMedicineById(created.getId());
        assertEquals(created.getId(), fetched.getId());
        assertEquals(new BigDecimal("15.50"), fetched.getPrice());
    }

    @Test
    void testStockUpdate() {
        MedicineRequest request = MedicineRequest.builder()
                .name("Stock Update Drug")
                .manufacturer("Test Pharma")
                .category("Analgesics")
                .prescriptionRequired(false)
                .price(new BigDecimal("20.00"))
                .stockQuantity(20)
                .expiryDate(LocalDate.now().plusYears(1))
                .batchNumber("TEST-BATCH-STOCK-" + System.currentTimeMillis())
                .build();

        MedicineResponse created = medicineService.createMedicine(request);
        MedicineResponse updated = medicineService.updateStock(created.getId(), 5);

        assertEquals(5, updated.getStockQuantity());
        assertEquals("LOW_STOCK", updated.getStockStatus());
    }

    @Test
    void testStockReductionAndInsufficientStock() {
        MedicineRequest request = MedicineRequest.builder()
                .name("Reduction Test Drug")
                .manufacturer("Test Pharma")
                .category("Antibiotics")
                .prescriptionRequired(true)
                .price(new BigDecimal("30.00"))
                .stockQuantity(10)
                .expiryDate(LocalDate.now().plusYears(1))
                .batchNumber("TEST-BATCH-RED-" + System.currentTimeMillis())
                .build();

        MedicineResponse created = medicineService.createMedicine(request);
        Long id = created.getId();

        // Reduce by 4 -> stock should be 6
        MedicineResponse reduced = medicineService.reduceStock(id, 4);
        assertEquals(6, reduced.getStockQuantity());

        // Attempt to reduce by 10 (which is greater than 6) -> should fail
        assertThrows(InsufficientStockException.class, () -> {
            medicineService.reduceStock(id, 10);
        });

        // Verify stock remains 6
        MedicineResponse current = medicineService.getMedicineById(id);
        assertEquals(6, current.getStockQuantity());
    }

    @Test
    void testRestoreStock() {
        MedicineRequest request = MedicineRequest.builder()
                .name("Restore Test Drug")
                .manufacturer("Test Pharma")
                .category("Analgesics")
                .prescriptionRequired(false)
                .price(new BigDecimal("10.00"))
                .stockQuantity(10)
                .expiryDate(LocalDate.now().plusYears(1))
                .batchNumber("TEST-BATCH-RES-" + System.currentTimeMillis())
                .build();

        MedicineResponse created = medicineService.createMedicine(request);
        medicineService.reduceStock(created.getId(), 5);
        assertEquals(5, medicineService.getMedicineById(created.getId()).getStockQuantity());

        medicineService.restoreStock(created.getId(), 5);
        assertEquals(10, medicineService.getMedicineById(created.getId()).getStockQuantity());
    }
}
