package com.apothecary.medicine.repository;

import com.apothecary.medicine.entity.Medicine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MedicineRepository extends JpaRepository<Medicine, Long> {

    List<Medicine> findByNameContainingIgnoreCase(String name);

    List<Medicine> findByCategoryIgnoreCase(String category);

    @Query("SELECT m FROM Medicine m WHERE m.stockQuantity <= :threshold ORDER BY m.stockQuantity ASC")
    List<Medicine> findLowStockMedicines(@Param("threshold") Integer threshold);

    boolean existsByBatchNumber(String batchNumber);

    /**
     * Atomic database reduction to safely prevent race conditions and overselling.
     * Returns 1 if stock was reduced, 0 if insufficient stock or id not found.
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Medicine m SET m.stockQuantity = m.stockQuantity - :quantity WHERE m.id = :id AND m.stockQuantity >= :quantity")
    int reduceStockAtomic(@Param("id") Long id, @Param("quantity") Integer quantity);

    /**
     * Atomic database update to restore stock upon cancellation or rollback.
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Medicine m SET m.stockQuantity = m.stockQuantity + :quantity WHERE m.id = :id")
    int restoreStockAtomic(@Param("id") Long id, @Param("quantity") Integer quantity);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Medicine m SET m.stockQuantity = :stockQuantity WHERE m.id = :id")
    int updateStockQuantity(@Param("id") Long id, @Param("stockQuantity") Integer stockQuantity);
}
