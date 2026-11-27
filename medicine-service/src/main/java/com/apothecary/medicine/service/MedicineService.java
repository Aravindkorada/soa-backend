package com.apothecary.medicine.service;

import com.apothecary.medicine.dto.MedicineRequest;
import com.apothecary.medicine.dto.MedicineResponse;
import com.apothecary.medicine.dto.StockResponse;

import java.util.List;

public interface MedicineService {

    List<MedicineResponse> getAllMedicines(String category);

    MedicineResponse getMedicineById(Long id);

    StockResponse getStock(Long id);

    List<MedicineResponse> searchMedicines(String name);

    MedicineResponse createMedicine(MedicineRequest request);

    MedicineResponse updateMedicine(Long id, MedicineRequest request);

    void deleteMedicine(Long id);

    MedicineResponse updateStock(Long id, Integer stockQuantity);

    MedicineResponse reduceStock(Long id, Integer quantity);

    MedicineResponse restoreStock(Long id, Integer quantity);

    List<MedicineResponse> getLowStockMedicines(Integer threshold);
}
