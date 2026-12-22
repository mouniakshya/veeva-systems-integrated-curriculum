package com.pharmatrack.config;

import com.pharmatrack.model.*;
import com.pharmatrack.repository.*;
import com.pharmatrack.service.PasswordUtil;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final BatchRepository batchRepository;
    private final QualityInspectionRepository inspectionRepository;
    private final ComplaintRepository complaintRepository;
    private final AuditLogRepository auditLogRepository;

    public DataInitializer(UserRepository userRepository,
                           ProductRepository productRepository,
                           BatchRepository batchRepository,
                           QualityInspectionRepository inspectionRepository,
                           ComplaintRepository complaintRepository,
                           AuditLogRepository auditLogRepository) {
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.batchRepository = batchRepository;
        this.inspectionRepository = inspectionRepository;
        this.complaintRepository = complaintRepository;
        this.auditLogRepository = auditLogRepository;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        User admin = userRepository.save(new User(
                "admin", PasswordUtil.hash("admin123"),
                "Ananya Sharma", "ananya.sharma@pharmatrack.local", Role.ADMIN));
        User inspector = userRepository.save(new User(
                "inspector", PasswordUtil.hash("inspector123"),
                "Dr. Rohan Verma", "rohan.verma@pharmatrack.local", Role.INSPECTOR));

        Product p1 = productRepository.save(new Product(
                "MED-1001", "Amoxicillin Trihydrate", "Antibiotic", "Capsule",
                "500 mg", "MediCore Labs", "15-25°C Dry Place"));
        Product p2 = productRepository.save(new Product(
                "MED-1002", "Paracetamol Forte", "Analgesic", "Tablet",
                "650 mg", "Apex BioPharma", "Below 30°C"));
        Product p3 = productRepository.save(new Product(
                "MED-1003", "Insulin Glargine", "Endocrine", "Injection",
                "100 IU/mL", "NovaLife Therapeutics", "2-8°C Refrigerated"));
        Product p4 = productRepository.save(new Product(
                "MED-1004", "Atorvastatin Calcium", "Cardiovascular", "Tablet",
                "20 mg", "MediCore Labs", "15-25°C Light-Resistant"));

        LocalDate today = LocalDate.now();

        Batch b1 = new Batch();
        b1.setBatchNumber("BCH-2026-101");
        b1.setProduct(p1);
        b1.setQuantity(12000);
        b1.setManufacturingDate(today.minusMonths(2));
        b1.setExpiryDate(today.plusMonths(18));
        b1.setFacility("Plant A - Line 2");
        b1.setStatus(BatchStatus.APPROVED);
        b1.setDistributionStatus(DistributionStatus.RELEASED);
        b1.setLastInspectedBy(inspector.getUsername());
        b1.setLastInspectedAt(LocalDateTime.now().minusDays(5));
        batchRepository.save(b1);

        Batch b2 = new Batch();
        b2.setBatchNumber("BCH-2026-102");
        b2.setProduct(p2);
        b2.setQuantity(25000);
        b2.setManufacturingDate(today.minusDays(10));
        b2.setExpiryDate(today.plusMonths(24));
        b2.setFacility("Plant A - Line 1");
        b2.setStatus(BatchStatus.PENDING_INSPECTION);
        b2.setDistributionStatus(DistributionStatus.NOT_RELEASED);
        batchRepository.save(b2);

        Batch b3 = new Batch();
        b3.setBatchNumber("BCH-2026-103");
        b3.setProduct(p3);
        b3.setQuantity(4500);
        b3.setManufacturingDate(today.minusMonths(5));
        b3.setExpiryDate(today.plusDays(14));
        b3.setFacility("Cold Chain Unit B");
        b3.setStatus(BatchStatus.APPROVED);
        b3.setDistributionStatus(DistributionStatus.NOT_RELEASED);
        b3.setLastInspectedBy(inspector.getUsername());
        b3.setLastInspectedAt(LocalDateTime.now().minusDays(14));
        batchRepository.save(b3);

        Batch b4 = new Batch();
        b4.setBatchNumber("BCH-2025-089");
        b4.setProduct(p4);
        b4.setQuantity(8000);
        b4.setManufacturingDate(today.minusMonths(24));
        b4.setExpiryDate(today.minusDays(12));
        b4.setFacility("Plant B - Line 3");
        b4.setStatus(BatchStatus.EXPIRED);
        b4.setDistributionStatus(DistributionStatus.BLOCKED);
        batchRepository.save(b4);

        Batch b5 = new Batch();
        b5.setBatchNumber("BCH-2026-104");
        b5.setProduct(p1);
        b5.setQuantity(9500);
        b5.setManufacturingDate(today.minusDays(20));
        b5.setExpiryDate(today.plusMonths(16));
        b5.setFacility("Plant A - Line 2");
        b5.setStatus(BatchStatus.REJECTED);
        b5.setDistributionStatus(DistributionStatus.BLOCKED);
        b5.setLastInspectedBy(inspector.getUsername());
        b5.setLastInspectedAt(LocalDateTime.now().minusDays(3));
        batchRepository.save(b5);

        QualityInspection qi1 = new QualityInspection();
        qi1.setBatch(b1);
        qi1.setInspectorUsername(inspector.getUsername());
        qi1.setInspectorName(inspector.getFullName());
        qi1.setResult(InspectionResult.PASSED);
        qi1.setPotencyPass(true);
        qi1.setPackagingPass(true);
        qi1.setVisualPass(true);
        qi1.setRemarks("Assay 99.4% within USP specification; blister seal integrity verified.");
        qi1.setInspectedAt(LocalDateTime.now().minusDays(5));
        inspectionRepository.save(qi1);

        QualityInspection qi2 = new QualityInspection();
        qi2.setBatch(b5);
        qi2.setInspectorUsername(inspector.getUsername());
        qi2.setInspectorName(inspector.getFullName());
        qi2.setResult(InspectionResult.FAILED);
        qi2.setPotencyPass(true);
        qi2.setPackagingPass(false);
        qi2.setVisualPass(true);
        qi2.setRemarks("Foil seal delamination observed on sample strips; batch quarantined.");
        qi2.setInspectedAt(LocalDateTime.now().minusDays(3));
        inspectionRepository.save(qi2);

        Complaint c1 = new Complaint();
        c1.setComplaintCode("CMP-2026-001");
        c1.setProduct(p1);
        c1.setBatch(b5);
        c1.setSeverity(ComplaintSeverity.HIGH);
        c1.setReportedBy("Regional Depot West");
        c1.setDescription("Secondary carton moisture ingress observed during pre-dispatch visual audit.");
        c1.setStatus(ComplaintStatus.UNDER_REVIEW);
        c1.setResolutionNotes("Packaging line calibration scheduled.");
        complaintRepository.save(c1);

        Complaint c2 = new Complaint();
        c2.setComplaintCode("CMP-2026-002");
        c2.setProduct(p2);
        c2.setBatch(b2);
        c2.setSeverity(ComplaintSeverity.LOW);
        c2.setReportedBy("Packaging QA");
        c2.setDescription("Minor label alignment shift on outer shipper box.");
        c2.setStatus(ComplaintStatus.OPEN);
        complaintRepository.save(c2);

        auditLogRepository.save(new AuditLog(
                admin.getUsername(), admin.getRole().name(), "BATCH", b1.getBatchNumber(),
                "CREATED", null, "PENDING_INSPECTION", "Initial production batch registered"));
        auditLogRepository.save(new AuditLog(
                inspector.getUsername(), inspector.getRole().name(), "BATCH", b1.getBatchNumber(),
                "INSPECTION_PASSED", "PENDING_INSPECTION", "APPROVED", "All quality checks passed"));
        auditLogRepository.save(new AuditLog(
                admin.getUsername(), admin.getRole().name(), "BATCH", b1.getBatchNumber(),
                "DISTRIBUTION_RELEASED", "NOT_RELEASED", "RELEASED", "Released to distribution network"));
        auditLogRepository.save(new AuditLog(
                inspector.getUsername(), inspector.getRole().name(), "BATCH", b5.getBatchNumber(),
                "INSPECTION_FAILED", "PENDING_INSPECTION", "REJECTED", "Packaging integrity check failed"));
    }
}
