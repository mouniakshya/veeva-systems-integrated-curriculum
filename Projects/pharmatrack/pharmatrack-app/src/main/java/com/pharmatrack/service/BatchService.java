package com.pharmatrack.service;

import com.pharmatrack.dto.BatchRequest;
import com.pharmatrack.exception.BusinessRuleException;
import com.pharmatrack.exception.ResourceNotFoundException;
import com.pharmatrack.model.*;
import com.pharmatrack.repository.BatchRepository;
import com.pharmatrack.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class BatchService {

    private final BatchRepository batchRepository;
    private final ProductRepository productRepository;
    private final AuditLogService auditLogService;

    public BatchService(BatchRepository batchRepository,
                        ProductRepository productRepository,
                        AuditLogService auditLogService) {
        this.batchRepository = batchRepository;
        this.productRepository = productRepository;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public List<Batch> findAll(BatchStatus statusFilter) {
        List<Batch> batches = batchRepository.findAllByOrderByIdDesc();
        syncExpiredStatuses(batches);
        if (statusFilter == null) {
            return batches;
        }
        return batches.stream()
                .filter(b -> b.getStatus() == statusFilter)
                .toList();
    }

    @Transactional
    public Batch findById(Long id) {
        Batch batch = batchRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Batch not found with ID: " + id));
        syncExpiredStatus(batch);
        return batch;
    }

    @Transactional
    public Batch create(BatchRequest req, User actor) {
        String batchNumber = req.getBatchNumber().trim().toUpperCase();
        if (batchRepository.existsByBatchNumberIgnoreCase(batchNumber)) {
            throw new BusinessRuleException("Batch number already exists: " + batchNumber);
        }
        if (!req.getExpiryDate().isAfter(req.getManufacturingDate())) {
            throw new BusinessRuleException("Expiry date must be after manufacturing date");
        }

        Product product = productRepository.findById(req.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Medicine not found with ID: " + req.getProductId()));
        if (!product.isActive()) {
            throw new BusinessRuleException("Cannot create batch for an inactive medicine");
        }

        Batch batch = new Batch();
        batch.setBatchNumber(batchNumber);
        batch.setProduct(product);
        batch.setQuantity(req.getQuantity());
        batch.setManufacturingDate(req.getManufacturingDate());
        batch.setExpiryDate(req.getExpiryDate());
        batch.setFacility(req.getFacility().trim());

        if (req.getExpiryDate().isBefore(LocalDate.now())) {
            batch.setStatus(BatchStatus.EXPIRED);
            batch.setDistributionStatus(DistributionStatus.BLOCKED);
        } else {
            batch.setStatus(BatchStatus.PENDING_INSPECTION);
            batch.setDistributionStatus(DistributionStatus.NOT_RELEASED);
        }

        Batch saved = batchRepository.save(batch);
        auditLogService.record(actor, "BATCH", saved.getBatchNumber(), "CREATED",
                null, saved.getStatus().name(),
                "Registered batch for " + product.getProductCode() + " (Qty: " + saved.getQuantity() + ")");
        return saved;
    }

    @Transactional
    public Batch releaseForDistribution(Long batchId, User actor) {
        Batch batch = findById(batchId);

        if (batch.isExpiredByDate() || batch.getStatus() == BatchStatus.EXPIRED) {
            batch.setStatus(BatchStatus.EXPIRED);
            batch.setDistributionStatus(DistributionStatus.BLOCKED);
            batchRepository.save(batch);
            throw new BusinessRuleException("Distribution blocked: Expired batch " + batch.getBatchNumber() + " cannot be distributed");
        }
        if (batch.getStatus() == BatchStatus.REJECTED) {
            throw new BusinessRuleException("Distribution blocked: Rejected batch " + batch.getBatchNumber() + " cannot be distributed");
        }
        if (batch.getStatus() != BatchStatus.APPROVED) {
            throw new BusinessRuleException("Distribution blocked: Batch " + batch.getBatchNumber() + " must pass quality inspection before distribution");
        }
        if (batch.getDistributionStatus() == DistributionStatus.RELEASED) {
            throw new BusinessRuleException("Batch " + batch.getBatchNumber() + " is already released for distribution");
        }

        String prevDist = batch.getDistributionStatus().name();
        batch.setDistributionStatus(DistributionStatus.RELEASED);
        Batch saved = batchRepository.save(batch);

        auditLogService.record(actor, "BATCH", saved.getBatchNumber(), "DISTRIBUTION_RELEASED",
                prevDist, DistributionStatus.RELEASED.name(),
                "Batch released for distribution");
        return saved;
    }

    @Transactional
    public void syncExpiredStatuses(List<Batch> batches) {
        batches.forEach(this::syncExpiredStatus);
    }

    private void syncExpiredStatus(Batch batch) {
        if (batch.isExpiredByDate() && batch.getStatus() != BatchStatus.EXPIRED) {
            batch.setStatus(BatchStatus.EXPIRED);
            batch.setDistributionStatus(DistributionStatus.BLOCKED);
            batchRepository.save(batch);
        }
    }
}
