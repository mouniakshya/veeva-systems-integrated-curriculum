package com.pharmatrack.service;

import com.pharmatrack.dto.ComplaintRequest;
import com.pharmatrack.dto.ComplaintStatusRequest;
import com.pharmatrack.exception.ResourceNotFoundException;
import com.pharmatrack.model.*;
import com.pharmatrack.repository.BatchRepository;
import com.pharmatrack.repository.ComplaintRepository;
import com.pharmatrack.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final ProductRepository productRepository;
    private final BatchRepository batchRepository;
    private final AuditLogService auditLogService;

    public ComplaintService(ComplaintRepository complaintRepository,
                            ProductRepository productRepository,
                            BatchRepository batchRepository,
                            AuditLogService auditLogService) {
        this.complaintRepository = complaintRepository;
        this.productRepository = productRepository;
        this.batchRepository = batchRepository;
        this.auditLogService = auditLogService;
    }

    public List<Complaint> findAll() {
        return complaintRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional
    public Complaint create(ComplaintRequest req, User actor) {
        Product product = productRepository.findById(req.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Medicine not found with ID: " + req.getProductId()));

        Batch batch = null;
        if (req.getBatchId() != null) {
            batch = batchRepository.findById(req.getBatchId())
                    .orElseThrow(() -> new ResourceNotFoundException("Batch not found with ID: " + req.getBatchId()));
        }

        Complaint complaint = new Complaint();
        complaint.setComplaintCode(generateCode());
        complaint.setProduct(product);
        complaint.setBatch(batch);
        complaint.setSeverity(req.getSeverity());
        complaint.setReportedBy(req.getReportedBy().trim());
        complaint.setDescription(req.getDescription().trim());
        complaint.setStatus(ComplaintStatus.OPEN);

        Complaint saved = complaintRepository.save(complaint);
        auditLogService.record(actor, "COMPLAINT", saved.getComplaintCode(), "CREATED",
                null, ComplaintStatus.OPEN.name(),
                "Reported " + saved.getSeverity() + " complaint for " + product.getProductCode());
        return saved;
    }

    @Transactional
    public Complaint updateStatus(Long id, ComplaintStatusRequest req, User actor) {
        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found with ID: " + id));

        String prev = complaint.getStatus().name();
        complaint.setStatus(req.getStatus());
        if (req.getResolutionNotes() != null) {
            complaint.setResolutionNotes(req.getResolutionNotes().trim());
        }
        Complaint saved = complaintRepository.save(complaint);

        auditLogService.record(actor, "COMPLAINT", saved.getComplaintCode(), "STATUS_UPDATED",
                prev, saved.getStatus().name(),
                saved.getResolutionNotes() != null && !saved.getResolutionNotes().isEmpty()
                        ? saved.getResolutionNotes()
                        : "Complaint status updated");
        return saved;
    }

    private String generateCode() {
        String suffix = UUID.randomUUID().toString().substring(0, 5).toUpperCase();
        String code = "CMP-" + LocalDate.now().getYear() + "-" + suffix;
        while (complaintRepository.existsByComplaintCodeIgnoreCase(code)) {
            code = "CMP-" + LocalDate.now().getYear() + "-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase();
        }
        return code;
    }
}
