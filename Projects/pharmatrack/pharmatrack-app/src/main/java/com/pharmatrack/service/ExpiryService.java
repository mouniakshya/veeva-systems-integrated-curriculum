package com.pharmatrack.service;

import com.pharmatrack.dto.ExpiryOverview;
import com.pharmatrack.model.Batch;
import com.pharmatrack.model.BatchStatus;
import com.pharmatrack.model.DistributionStatus;
import com.pharmatrack.model.User;
import com.pharmatrack.repository.BatchRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
public class ExpiryService {

    private static final int DEFAULT_WARNING_DAYS = 30;

    private final BatchRepository batchRepository;
    private final BatchService batchService;
    private final AuditLogService auditLogService;

    public ExpiryService(BatchRepository batchRepository,
                         BatchService batchService,
                         AuditLogService auditLogService) {
        this.batchRepository = batchRepository;
        this.batchService = batchService;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public ExpiryOverview getExpiryOverview(int daysAhead) {
        int window = daysAhead > 0 ? daysAhead : DEFAULT_WARNING_DAYS;
        List<Batch> all = batchService.findAll(null);
        LocalDate today = LocalDate.now();
        LocalDate cutoff = today.plusDays(window);

        List<Batch> expired = all.stream()
                .filter(b -> b.getStatus() == BatchStatus.EXPIRED || b.getExpiryDate().isBefore(today))
                .sorted(Comparator.comparing(Batch::getExpiryDate))
                .toList();

        List<Batch> expiringSoon = all.stream()
                .filter(b -> b.getStatus() != BatchStatus.EXPIRED
                        && !b.getExpiryDate().isBefore(today)
                        && !b.getExpiryDate().isAfter(cutoff))
                .sorted(Comparator.comparing(Batch::getExpiryDate))
                .toList();

        return new ExpiryOverview(expired, expiringSoon, window);
    }

    @Transactional
    public Batch quarantineBatch(Long batchId, User actor) {
        Batch batch = batchService.findById(batchId);
        String prevStatus = batch.getStatus().name();
        if (batch.isExpiredByDate()) {
            batch.setStatus(BatchStatus.EXPIRED);
        } else {
            batch.setStatus(BatchStatus.REJECTED);
        }
        batch.setDistributionStatus(DistributionStatus.BLOCKED);
        Batch saved = batchRepository.save(batch);

        auditLogService.record(actor, "BATCH", saved.getBatchNumber(), "QUARANTINED",
                prevStatus, saved.getStatus().name(),
                "Batch quarantined and distribution blocked via Expiry Monitor");
        return saved;
    }
}
