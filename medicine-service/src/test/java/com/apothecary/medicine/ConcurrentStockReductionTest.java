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
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ConcurrentStockReductionTest {

    @Autowired
    private MedicineService medicineService;

    /**
     * Section 11 & Section 32 Exact Scenario:
     * Initial stock = 10
     * Customer A orders 7
     * Customer B orders 5
     * The system must NOT allow both orders to succeed.
     * Inventory must NEVER become negative.
     */
    @Test
    void testConcurrentOrdersA7AndB5WithInitialStock10() throws Exception {
        MedicineRequest request = MedicineRequest.builder()
                .name("Paracetamol Concurrency Demo")
                .description("Concurrency validation medicine")
                .manufacturer("Apothecary Lab")
                .category("Analgesics")
                .prescriptionRequired(false)
                .price(new BigDecimal("12.50"))
                .stockQuantity(10) // Initial stock = 10
                .expiryDate(LocalDate.now().plusMonths(12))
                .batchNumber("CONCUR-PCM-" + System.currentTimeMillis())
                .build();

        MedicineResponse medicine = medicineService.createMedicine(request);
        Long medicineId = medicine.getId();

        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch startGate = new CountDownLatch(1);
        CountDownLatch endGate = new CountDownLatch(2);

        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failureCount = new AtomicInteger(0);

        // Task A: Order 7
        executor.submit(() -> {
            try {
                startGate.await();
                medicineService.reduceStock(medicineId, 7);
                successCount.incrementAndGet();
            } catch (InsufficientStockException e) {
                failureCount.incrementAndGet();
            } catch (Exception e) {
                // other errors
            } finally {
                endGate.countDown();
            }
        });

        // Task B: Order 5
        executor.submit(() -> {
            try {
                startGate.await();
                medicineService.reduceStock(medicineId, 5);
                successCount.incrementAndGet();
            } catch (InsufficientStockException e) {
                failureCount.incrementAndGet();
            } catch (Exception e) {
                // other errors
            } finally {
                endGate.countDown();
            }
        });

        // Trigger simultaneous start
        startGate.countDown();
        boolean completed = endGate.await(5, TimeUnit.SECONDS);
        assertTrue(completed, "Threads timed out");
        executor.shutdown();

        // Exactly one order MUST succeed and one MUST fail
        assertEquals(1, successCount.get(), "Expected exactly 1 order to succeed");
        assertEquals(1, failureCount.get(), "Expected exactly 1 order to fail with InsufficientStock");

        // Remaining stock MUST be either 3 (if 7 won) or 5 (if 5 won), NEVER negative (-2)
        MedicineResponse finalState = medicineService.getMedicineById(medicineId);
        assertTrue(finalState.getStockQuantity() >= 0, "Stock must never become negative!");
        assertTrue(finalState.getStockQuantity() == 3 || finalState.getStockQuantity() == 5,
                "Final stock should be 3 or 5, but was: " + finalState.getStockQuantity());
    }

    /**
     * Heavy Concurrency Test:
     * 10 concurrent threads each trying to purchase 2 units from initial stock of 10.
     * Total requested = 20 units.
     * Available = 10 units.
     * Exactly 5 threads MUST succeed, 5 MUST fail, final stock MUST be 0.
     */
    @Test
    void testHeavyConcurrentStockDepletion() throws Exception {
        MedicineRequest request = MedicineRequest.builder()
                .name("High Concurrency Depletion Drug")
                .manufacturer("Lab")
                .category("Antibiotics")
                .prescriptionRequired(false)
                .price(new BigDecimal("25.00"))
                .stockQuantity(10)
                .expiryDate(LocalDate.now().plusMonths(12))
                .batchNumber("CONCUR-HEAVY-" + System.currentTimeMillis())
                .build();

        MedicineResponse medicine = medicineService.createMedicine(request);
        Long medicineId = medicine.getId();

        int numThreads = 10;
        ExecutorService executor = Executors.newFixedThreadPool(numThreads);
        CountDownLatch startSignal = new CountDownLatch(1);
        CountDownLatch doneSignal = new CountDownLatch(numThreads);

        AtomicInteger successes = new AtomicInteger(0);
        AtomicInteger failures = new AtomicInteger(0);

        for (int i = 0; i < numThreads; i++) {
            executor.submit(() -> {
                try {
                    startSignal.await();
                    medicineService.reduceStock(medicineId, 2);
                    successes.incrementAndGet();
                } catch (InsufficientStockException e) {
                    failures.incrementAndGet();
                } catch (Exception ignored) {
                } finally {
                    doneSignal.countDown();
                }
            });
        }

        startSignal.countDown();
        doneSignal.await(5, TimeUnit.SECONDS);
        executor.shutdown();

        assertEquals(5, successes.get(), "Exactly 5 reductions of 2 should succeed (10 units total)");
        assertEquals(5, failures.get(), "Exactly 5 reductions should be rejected due to insufficient stock");

        MedicineResponse finalMed = medicineService.getMedicineById(medicineId);
        assertEquals(0, finalMed.getStockQuantity(), "Stock must reach exactly 0, never negative");
    }
}
