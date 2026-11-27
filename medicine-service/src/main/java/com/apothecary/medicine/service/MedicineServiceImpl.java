package com.apothecary.medicine.service;

import com.apothecary.medicine.dto.MedicineRequest;
import com.apothecary.medicine.dto.MedicineResponse;
import com.apothecary.medicine.dto.StockResponse;
import com.apothecary.medicine.entity.Medicine;
import com.apothecary.medicine.exception.InsufficientStockException;
import com.apothecary.medicine.exception.ResourceNotFoundException;
import com.apothecary.medicine.repository.MedicineRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MedicineServiceImpl implements MedicineService {

    private static final Logger logger = LoggerFactory.getLogger(MedicineServiceImpl.class);

    @Autowired
    private MedicineRepository medicineRepository;

    @Override
    @Transactional(readOnly = true)
    public List<MedicineResponse> getAllMedicines(String category) {
        List<Medicine> list = (category != null && !category.isBlank())
                ? medicineRepository.findByCategoryIgnoreCase(category.trim())
                : medicineRepository.findAll();

        return list.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public MedicineResponse getMedicineById(Long id) {
        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine not found with id: " + id));
        return mapToResponse(medicine);
    }

    @Override
    @Transactional(readOnly = true)
    public StockResponse getStock(Long id) {
        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine not found with id: " + id));

        String status = "IN_STOCK";
        if (medicine.getStockQuantity() == null || medicine.getStockQuantity() <= 0) {
            status = "OUT_OF_STOCK";
        } else if (medicine.getStockQuantity() <= 15) {
            status = "LOW_STOCK";
        }

        return StockResponse.builder()
                .medicineId(medicine.getId())
                .medicineName(medicine.getName())
                .stockQuantity(medicine.getStockQuantity() != null ? medicine.getStockQuantity() : 0)
                .stockStatus(status)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MedicineResponse> searchMedicines(String name) {
        return medicineRepository.findByNameContainingIgnoreCase(name).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public MedicineResponse createMedicine(MedicineRequest request) {
        logger.info("Admin creating new medicine: {}", request.getName());

        Medicine medicine = Medicine.builder()
                .name(request.getName())
                .description(request.getDescription())
                .manufacturer(request.getManufacturer())
                .category(request.getCategory())
                .prescriptionRequired(request.getPrescriptionRequired())
                .price(request.getPrice())
                .stockQuantity(request.getStockQuantity())
                .expiryDate(request.getExpiryDate())
                .batchNumber(request.getBatchNumber())
                .build();

        Medicine saved = medicineRepository.save(medicine);
        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public MedicineResponse updateMedicine(Long id, MedicineRequest request) {
        logger.info("Admin updating medicine ID: {}", id);
        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine not found with id: " + id));

        medicine.setName(request.getName());
        medicine.setDescription(request.getDescription());
        medicine.setManufacturer(request.getManufacturer());
        medicine.setCategory(request.getCategory());
        medicine.setPrescriptionRequired(request.getPrescriptionRequired());
        medicine.setPrice(request.getPrice());
        medicine.setStockQuantity(request.getStockQuantity());
        medicine.setExpiryDate(request.getExpiryDate());
        medicine.setBatchNumber(request.getBatchNumber());

        Medicine updated = medicineRepository.save(medicine);
        return mapToResponse(updated);
    }

    @Override
    @Transactional
    public void deleteMedicine(Long id) {
        logger.info("Admin deleting medicine ID: {}", id);
        if (!medicineRepository.existsById(id)) {
            throw new ResourceNotFoundException("Medicine not found with id: " + id);
        }
        medicineRepository.deleteById(id);
    }

    @Override
    @Transactional
    public MedicineResponse updateStock(Long id, Integer stockQuantity) {
        logger.info("Admin manually updating stock for medicine ID {} to {}", id, stockQuantity);
        if (!medicineRepository.existsById(id)) {
            throw new ResourceNotFoundException("Medicine not found with id: " + id);
        }
        medicineRepository.updateStockQuantity(id, stockQuantity);
        Medicine updated = medicineRepository.findById(id).orElseThrow();
        return mapToResponse(updated);
    }

    /**
     * Safe, atomic stock reduction ensuring no race conditions, concurrency anomalies,
     * or negative inventory.
     */
    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public MedicineResponse reduceStock(Long id, Integer quantity) {
        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine not found with id: " + id));

        int rowsAffected = medicineRepository.reduceStockAtomic(id, quantity);
        if (rowsAffected == 0) {
            logger.warn("Atomic reduction failed for medicine ID {}. Requested: {}, Available: {}",
                    id, quantity, medicine.getStockQuantity());
            throw new InsufficientStockException("Insufficient stock for medicine: " + medicine.getName() +
                    ". Requested: " + quantity + ", Available: " + medicine.getStockQuantity());
        }

        logger.info("Stock atomic reduction successful for medicine ID {}: -{}", id, quantity);
        Medicine updated = medicineRepository.findById(id).orElseThrow();
        return mapToResponse(updated);
    }

    @Override
    @Transactional
    public MedicineResponse restoreStock(Long id, Integer quantity) {
        logger.info("Restoring stock for medicine ID {}: +{}", id, quantity);
        if (!medicineRepository.existsById(id)) {
            throw new ResourceNotFoundException("Medicine not found with id: " + id);
        }
        medicineRepository.restoreStockAtomic(id, quantity);
        Medicine updated = medicineRepository.findById(id).orElseThrow();
        return mapToResponse(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MedicineResponse> getLowStockMedicines(Integer threshold) {
        int limit = (threshold != null && threshold > 0) ? threshold : 15;
        return medicineRepository.findLowStockMedicines(limit).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private MedicineResponse mapToResponse(Medicine med) {
        String status = "IN_STOCK";
        if (med.getStockQuantity() == null || med.getStockQuantity() <= 0) {
            status = "OUT_OF_STOCK";
        } else if (med.getStockQuantity() <= 15) {
            status = "LOW_STOCK";
        }

        return MedicineResponse.builder()
                .id(med.getId())
                .name(med.getName())
                .description(med.getDescription())
                .manufacturer(med.getManufacturer())
                .category(med.getCategory())
                .prescriptionRequired(med.getPrescriptionRequired())
                .price(med.getPrice())
                .stockQuantity(med.getStockQuantity())
                .expiryDate(med.getExpiryDate())
                .batchNumber(med.getBatchNumber())
                .stockStatus(status)
                .createdAt(med.getCreatedAt())
                .updatedAt(med.getUpdatedAt())
                .build();
    }
}
