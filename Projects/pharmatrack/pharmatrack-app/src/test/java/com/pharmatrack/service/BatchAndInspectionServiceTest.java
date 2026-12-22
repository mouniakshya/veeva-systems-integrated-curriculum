package com.pharmatrack.service;

import com.pharmatrack.dto.BatchRequest;
import com.pharmatrack.dto.InspectionRequest;
import com.pharmatrack.dto.ProductRequest;
import com.pharmatrack.exception.BusinessRuleException;
import com.pharmatrack.model.*;
import com.pharmatrack.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class BatchAndInspectionServiceTest {

    @Autowired
    private ProductService productService;
    @Autowired
    private BatchService batchService;
    @Autowired
    private InspectionService inspectionService;
    @Autowired
    private UserRepository userRepository;

    @Test
    void passedInspectionApprovesBatchAndAllowsDistribution() {
        User admin = userRepository.findByUsernameIgnoreCase("admin").orElseThrow();
        User inspector = userRepository.findByUsernameIgnoreCase("inspector").orElseThrow();

        Product product = createTestProduct(admin, "MED-UNIT-1");
        Batch batch = createTestBatch(admin, product, "BCH-UNIT-1", LocalDate.now().plusMonths(12));

        assertEquals(BatchStatus.PENDING_INSPECTION, batch.getStatus());

        InspectionRequest inspReq = new InspectionRequest();
        inspReq.setBatchId(batch.getId());
        inspReq.setResult(InspectionResult.PASSED);
        inspReq.setPotencyPass(true);
        inspReq.setPackagingPass(true);
        inspReq.setVisualPass(true);
        inspReq.setRemarks("All specs verified");

        QualityInspection inspection = inspectionService.submitInspection(inspReq, inspector);
        assertEquals(InspectionResult.PASSED, inspection.getResult());

        Batch approved = batchService.findById(batch.getId());
        assertEquals(BatchStatus.APPROVED, approved.getStatus());

        Batch released = batchService.releaseForDistribution(batch.getId(), admin);
        assertEquals(DistributionStatus.RELEASED, released.getDistributionStatus());
    }

    @Test
    void failedInspectionRejectsBatchAndBlocksDistribution() {
        User admin = userRepository.findByUsernameIgnoreCase("admin").orElseThrow();
        User inspector = userRepository.findByUsernameIgnoreCase("inspector").orElseThrow();

        Product product = createTestProduct(admin, "MED-UNIT-2");
        Batch batch = createTestBatch(admin, product, "BCH-UNIT-2", LocalDate.now().plusMonths(12));

        InspectionRequest inspReq = new InspectionRequest();
        inspReq.setBatchId(batch.getId());
        inspReq.setResult(InspectionResult.FAILED);
        inspReq.setPotencyPass(false);
        inspReq.setPackagingPass(true);
        inspReq.setVisualPass(true);
        inspReq.setRemarks("Low assay potency");

        inspectionService.submitInspection(inspReq, inspector);

        Batch rejected = batchService.findById(batch.getId());
        assertEquals(BatchStatus.REJECTED, rejected.getStatus());
        assertEquals(DistributionStatus.BLOCKED, rejected.getDistributionStatus());

        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
                () -> batchService.releaseForDistribution(batch.getId(), admin));
        assertTrue(ex.getMessage().contains("Rejected"));
    }

    @Test
    void expiredBatchCannotBeApproved() {
        User admin = userRepository.findByUsernameIgnoreCase("admin").orElseThrow();
        User inspector = userRepository.findByUsernameIgnoreCase("inspector").orElseThrow();

        Product product = createTestProduct(admin, "MED-UNIT-3");
        Batch expiredBatch = createTestBatch(admin, product, "BCH-UNIT-3", LocalDate.now().minusDays(2));
        assertEquals(BatchStatus.EXPIRED, expiredBatch.getStatus());

        InspectionRequest inspReq = new InspectionRequest();
        inspReq.setBatchId(expiredBatch.getId());
        inspReq.setResult(InspectionResult.PASSED);

        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
                () -> inspectionService.submitInspection(inspReq, inspector));
        assertTrue(ex.getMessage().contains("expired"));
    }

    private Product createTestProduct(User admin, String code) {
        ProductRequest req = new ProductRequest();
        req.setProductCode(code);
        req.setName("Test Medicine " + code);
        req.setCategory("Analgesic");
        req.setDosageForm("Tablet");
        req.setStrength("250 mg");
        req.setManufacturer("PharmaTest");
        req.setStorageCondition("15-25°C");
        return productService.create(req, admin);
    }

    private Batch createTestBatch(User admin, Product product, String batchNumber, LocalDate expiry) {
        BatchRequest req = new BatchRequest();
        req.setBatchNumber(batchNumber);
        req.setProductId(product.getId());
        req.setQuantity(1000);
        req.setManufacturingDate(LocalDate.now().minusMonths(2));
        req.setExpiryDate(expiry);
        req.setFacility("Unit Test Line");
        return batchService.create(req, admin);
    }
}
