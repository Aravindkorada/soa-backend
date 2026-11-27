package com.apothecary.medicine.config;

import com.apothecary.medicine.entity.Medicine;
import com.apothecary.medicine.repository.MedicineRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    @Autowired
    private MedicineRepository medicineRepository;

    @Override
    public void run(String... args) {
        if (medicineRepository.count() == 0) {
            logger.info("Seeding initial realistic sample medicines for Apothecary Express...");

            List<Medicine> initialMedicines = List.of(
                    Medicine.builder()
                            .name("Paracetamol 500mg Tablets")
                            .description("Fast-acting antipyretic and analgesic for relief of mild to moderate fever and headache.")
                            .manufacturer("Apothecary Pharma Ltd")
                            .category("Analgesics")
                            .prescriptionRequired(false)
                            .price(new BigDecimal("12.50"))
                            .stockQuantity(10) // Set to 10 as specified for testing scenario
                            .expiryDate(LocalDate.now().plusMonths(18))
                            .batchNumber("BATCH-PCM-2026A")
                            .build(),

                    Medicine.builder()
                            .name("Amoxicillin 250mg Capsules")
                            .description("Broad-spectrum penicillin antibiotic used to treat bacterial infections of the respiratory tract.")
                            .manufacturer("MedLife BioTech")
                            .category("Antibiotics")
                            .prescriptionRequired(true)
                            .price(new BigDecimal("45.00"))
                            .stockQuantity(50)
                            .expiryDate(LocalDate.now().plusMonths(24))
                            .batchNumber("BATCH-AMX-2026B")
                            .build(),

                    Medicine.builder()
                            .name("Cetirizine 10mg Tablets")
                            .description("Non-sedating antihistamine for seasonal allergic rhinitis, hives, and allergy symptoms.")
                            .manufacturer("AllergoCare Labs")
                            .category("Antihistamines")
                            .prescriptionRequired(false)
                            .price(new BigDecimal("18.00"))
                            .stockQuantity(120)
                            .expiryDate(LocalDate.now().plusMonths(30))
                            .batchNumber("BATCH-CTZ-2026C")
                            .build(),

                    Medicine.builder()
                            .name("Azithromycin 500mg Tablets")
                            .description("Macrolide antibiotic for community-acquired respiratory tract and dermatological infections.")
                            .manufacturer("Global Health Sciences")
                            .category("Antibiotics")
                            .prescriptionRequired(true)
                            .price(new BigDecimal("95.00"))
                            .stockQuantity(35)
                            .expiryDate(LocalDate.now().plusMonths(14))
                            .batchNumber("BATCH-AZM-2026D")
                            .build(),

                    Medicine.builder()
                            .name("Ibuprofen 400mg Film-Coated Tablets")
                            .description("Non-steroidal anti-inflammatory drug (NSAID) for muscle aches, inflammation, and joint pain.")
                            .manufacturer("Zenith Healthcare")
                            .category("Analgesics")
                            .prescriptionRequired(false)
                            .price(new BigDecimal("22.50"))
                            .stockQuantity(80)
                            .expiryDate(LocalDate.now().plusMonths(20))
                            .batchNumber("BATCH-IBU-2026E")
                            .build(),

                    Medicine.builder()
                            .name("Omeprazole 20mg Delayed-Release")
                            .description("Proton pump inhibitor (PPI) for gastric reflux, heartburn, and stomach acid management.")
                            .manufacturer("GastroGuard Pharma")
                            .category("Gastrointestinal")
                            .prescriptionRequired(false)
                            .price(new BigDecimal("32.00"))
                            .stockQuantity(65)
                            .expiryDate(LocalDate.now().plusMonths(22))
                            .batchNumber("BATCH-OMP-2026F")
                            .build(),

                    Medicine.builder()
                            .name("Metformin 500mg Extended Release")
                            .description("Oral hypoglycemic biguanide medication for the management of type 2 diabetes mellitus.")
                            .manufacturer("EndoCare Therapeutics")
                            .category("Antidiabetics")
                            .prescriptionRequired(true)
                            .price(new BigDecimal("28.75"))
                            .stockQuantity(90)
                            .expiryDate(LocalDate.now().plusMonths(26))
                            .batchNumber("BATCH-MET-2026G")
                            .build(),

                    Medicine.builder()
                            .name("Amlodipine 5mg Tablets")
                            .description("Calcium channel blocker for the treatment of high blood pressure and coronary artery disease.")
                            .manufacturer("CardioPulse Labs")
                            .category("Cardiovascular")
                            .prescriptionRequired(true)
                            .price(new BigDecimal("35.00"))
                            .stockQuantity(12) // Low Stock Trigger (< 15)
                            .expiryDate(LocalDate.now().plusMonths(16))
                            .batchNumber("BATCH-AML-2026H")
                            .build(),

                    Medicine.builder()
                            .name("Atorvastatin 10mg Tablets")
                            .description("HMG-CoA reductase inhibitor (statin) used to lower lipid and cholesterol levels.")
                            .manufacturer("CardioPulse Labs")
                            .category("Cardiovascular")
                            .prescriptionRequired(true)
                            .price(new BigDecimal("55.00"))
                            .stockQuantity(8) // Low Stock Trigger (< 15)
                            .expiryDate(LocalDate.now().plusMonths(12))
                            .batchNumber("BATCH-ATV-2026I")
                            .build(),

                    Medicine.builder()
                            .name("Pantoprazole 40mg Gastro-Resistant")
                            .description("Effective acid suppression medication for erosive esophagitis and Zollinger-Ellison syndrome.")
                            .manufacturer("GastroGuard Pharma")
                            .category("Gastrointestinal")
                            .prescriptionRequired(true)
                            .price(new BigDecimal("42.00"))
                            .stockQuantity(70)
                            .expiryDate(LocalDate.now().plusMonths(19))
                            .batchNumber("BATCH-PAN-2026J")
                            .build()
            );

            medicineRepository.saveAll(initialMedicines);
            logger.info("Successfully seeded {} sample medicines.", initialMedicines.size());
        }
    }
}
