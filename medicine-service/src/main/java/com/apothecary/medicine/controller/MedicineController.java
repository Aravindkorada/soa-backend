package com.apothecary.medicine.controller;

import com.apothecary.medicine.dto.MedicineRequest;
import com.apothecary.medicine.dto.MedicineResponse;
import com.apothecary.medicine.dto.ReduceStockRequest;
import com.apothecary.medicine.dto.StockResponse;
import com.apothecary.medicine.dto.StockUpdateRequest;
import com.apothecary.medicine.service.MedicineService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.context.ServletWebServerApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/medicines")
public class MedicineController {

    private static final Logger logger = LoggerFactory.getLogger(MedicineController.class);

    @Autowired
    private MedicineService medicineService;

    @Value("${server.port:8082}")
    private String serverPort;

    @Autowired(required = false)
    private Environment env;

    @Autowired(required = false)
    private ServletWebServerApplicationContext webServerContext;

    private String getEffectivePort() {
        if (webServerContext != null && webServerContext.getWebServer() != null) {
            int port = webServerContext.getWebServer().getPort();
            if (port > 0) {
                return String.valueOf(port);
            }
        }
        if (env != null && env.getProperty("local.server.port") != null) {
            return env.getProperty("local.server.port");
        }
        return serverPort;
    }

    @GetMapping("/instance-info")
    public ResponseEntity<Map<String, Object>> getInstanceInfo(HttpServletResponse response) {
        String port = getEffectivePort();
        response.addHeader("X-Served-By-Port", port);
        logger.info("[MEDICINE-SERVICE port: {}] Handling /instance-info diagnostic probe", port);
        Map<String, Object> info = new HashMap<>();
        info.put("service", "MEDICINE-SERVICE");
        info.put("port", port);
        info.put("message", "Request routed successfully via Spring Cloud LoadBalancer");
        info.put("timestamp", java.time.LocalDateTime.now().toString());
        return ResponseEntity.ok(info);
    }

    @GetMapping
    public ResponseEntity<List<MedicineResponse>> getAllMedicines(
            @RequestParam(value = "category", required = false) String category,
            HttpServletResponse response) {
        String port = getEffectivePort();
        response.addHeader("X-Served-By-Port", port);
        logger.info("[MEDICINE-SERVICE port: {}] Handling GET /api/medicines (category: {})", port, category);
        List<MedicineResponse> medicines = medicineService.getAllMedicines(category);
        return ResponseEntity.ok(medicines);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MedicineResponse> getMedicineById(@PathVariable("id") Long id, HttpServletResponse response) {
        String port = getEffectivePort();
        response.addHeader("X-Served-By-Port", port);
        logger.info("[MEDICINE-SERVICE port: {}] Handling GET /api/medicines/{}", port, id);
        MedicineResponse medicine = medicineService.getMedicineById(id);
        return ResponseEntity.ok(medicine);
    }

    @GetMapping("/{id}/stock")
    public ResponseEntity<StockResponse> getMedicineStock(@PathVariable("id") Long id, HttpServletResponse response) {
        String port = getEffectivePort();
        response.addHeader("X-Served-By-Port", port);
        logger.info("[MEDICINE-SERVICE port: {}] Handling GET /api/medicines/{}/stock", port, id);
        StockResponse stock = medicineService.getStock(id);
        return ResponseEntity.ok(stock);
    }

    @GetMapping("/search")
    public ResponseEntity<List<MedicineResponse>> searchMedicines(
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "query", required = false) String query) {
        String searchTerm = (name != null && !name.isBlank()) ? name : query;
        if (searchTerm == null || searchTerm.isBlank()) {
            return ResponseEntity.ok(medicineService.getAllMedicines(null));
        }
        List<MedicineResponse> results = medicineService.searchMedicines(searchTerm);
        return ResponseEntity.ok(results);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MedicineResponse> createMedicine(@Valid @RequestBody MedicineRequest request) {
        MedicineResponse created = medicineService.createMedicine(request);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MedicineResponse> updateMedicine(
            @PathVariable("id") Long id,
            @Valid @RequestBody MedicineRequest request) {
        MedicineResponse updated = medicineService.updateMedicine(id, request);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteMedicine(@PathVariable("id") Long id) {
        medicineService.deleteMedicine(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/stock")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MedicineResponse> updateStock(
            @PathVariable("id") Long id,
            @Valid @RequestBody StockUpdateRequest request) {
        MedicineResponse updated = medicineService.updateStock(id, request.getStockQuantity());
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}/reduce-stock")
    public ResponseEntity<MedicineResponse> reduceStock(
            @PathVariable("id") Long id,
            @Valid @RequestBody ReduceStockRequest request) {
        MedicineResponse updated = medicineService.reduceStock(id, request.getQuantity());
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}/restore-stock")
    public ResponseEntity<MedicineResponse> restoreStock(
            @PathVariable("id") Long id,
            @Valid @RequestBody ReduceStockRequest request) {
        MedicineResponse updated = medicineService.restoreStock(id, request.getQuantity());
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/low-stock")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<MedicineResponse>> getLowStockMedicines(
            @RequestParam(value = "threshold", required = false, defaultValue = "15") Integer threshold) {
        List<MedicineResponse> lowStock = medicineService.getLowStockMedicines(threshold);
        return ResponseEntity.ok(lowStock);
    }
}
