package com.pharmatrack.service;

import com.pharmatrack.dto.InspectionRequest;
import com.pharmatrack.exception.BusinessRuleException;
import com.pharmatrack.model.*;
import com.pharmatrack.repository.BatchRepository;
import com.pharmatrack.repository.QualityInspectionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class InspectionService {

    private final QualityInspectionRepository inspectionRepository;
    private final BatchRepository batchRepository;
    private final BatchService batchService;
    private final AuditLogService auditLogService;

    public InspectionService(QualityInspectionRepository inspectionRepository,
                             BatchRepository batchRepository,
                             BatchService batchService,
                             AuditLogService auditLogService) {
        this.inspectionRepository = inspectionRepository;
        this.batchRepository = batchRepository;
        this.batchService = batchService;
        this.auditLogService = auditLogService;
    }

    public List<QualityInspection> findAll() {
        return inspectionRepository.findAllByOrderByInspectedAtDesc();
    }

    @Transactional
    public QualityInspection submitInspection(InspectionRequest req, User inspector) {
        Batch batch = batchService.findById(req.getBatchId());

        if (batch.isExpiredByDate() || batch.getStatus() == BatchStatus.EXPIRED) {
            batch.setStatus(BatchStatus.EXPIRED);
            batch.setDistributionStatus(DistributionStatus.BLOCKED);
            batchRepository.save(batch);
            if (req.getResult() == InspectionResult.PASSED) {
                throw new BusinessRuleException("Cannot approve an expired batch (" + batch.getBatchNumber() + ")");
            }
        }

        if (batch.getDistributionStatus() == DistributionStatus.RELEASED) {
            throw new BusinessRuleException("Cannot re-inspect a batch already released for distribution");
        }

        if (req.getResult() == InspectionResult.PASSED
                && (!req.isPotencyPass() || !req.isPackagingPass() || !req.isVisualPass())) {
            throw new BusinessRuleException("All quality checks (potency, packaging, visual) must pass to approve a batch");
        }

        QualityInspection inspection = new QualityInspection();
        inspection.setBatch(batch);
        inspection.setInspectorUsername(inspector.getUsername());
        inspection.setInspectorName(inspector.getFullName());
        inspection.setResult(req.getResult());
        inspection.setPotencyPass(req.isPotencyPass());
        inspection.setPackagingPass(req.isPackagingPass());
        inspection.setVisualPass(req.isVisualPass());
        inspection.setRemarks(req.getRemarks() != null ? req.getRemarks().trim() : "");
        inspection.setInspectedAt(LocalDateTime.now());

        QualityInspection savedInspection = inspectionRepository.save(inspection);

        String previousStatus = batch.getStatus().name();
        if (batch.isExpiredByDate()) {
            batch.setStatus(BatchStatus.EXPIRED);
            batch.setDistributionStatus(DistributionStatus.BLOCKED);
        } else if (req.getResult() == InspectionResult.PASSED) {
            batch.setStatus(BatchStatus.APPROVED);
            batch.setDistributionStatus(DistributionStatus.NOT_RELEASED);
        } else {
            batch.setStatus(BatchStatus.REJECTED);
            batch.setDistributionStatus(DistributionStatus.BLOCKED);
        }
        batch.setLastInspectedBy(inspector.getUsername());
        batch.setLastInspectedAt(savedInspection.getInspectedAt());
        batchRepository.save(batch);

        auditLogService.record(inspector, "BATCH", batch.getBatchNumber(),
                "INSPECTION_" + req.getResult().name(),
                previousStatus, batch.getStatus().name(),
                savedInspection.getRemarks().isEmpty()
                        ? "Quality inspection recorded as " + req.getResult().name()
                        : savedInspection.getRemarks());

        return savedInspection;
    }
}
