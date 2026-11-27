package com.apothecary.order.client;

import com.apothecary.order.client.dto.MedicineDTO;
import com.apothecary.order.client.dto.ReduceStockRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "MEDICINE-SERVICE")
public interface MedicineServiceClient {

    @GetMapping("/api/medicines/{id}")
    MedicineDTO getMedicineById(@PathVariable("id") Long id);

    @PatchMapping("/api/medicines/{id}/reduce-stock")
    MedicineDTO reduceStock(@PathVariable("id") Long id, @RequestBody ReduceStockRequest request);

    @PatchMapping("/api/medicines/{id}/restore-stock")
    MedicineDTO restoreStock(@PathVariable("id") Long id, @RequestBody ReduceStockRequest request);
}
