package com.pharmatrack.service;

import com.pharmatrack.dto.ReportSummary;
import com.pharmatrack.model.*;
import com.pharmatrack.repository.ComplaintRepository;
import com.pharmatrack.repository.ProductRepository;
import com.pharmatrack.repository.QualityInspectionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReportService {

    private final ProductRepository productRepository;
    private final BatchService batchService;
    private final QualityInspectionRepository inspectionRepository;
    private final ComplaintRepository complaintRepository;

    public ReportService(ProductRepository productRepository,
                         BatchService batchService,
                         QualityInspectionRepository inspectionRepository,
                         ComplaintRepository complaintRepository) {
        this.productRepository = productRepository;
        this.batchService = batchService;
        this.inspectionRepository = inspectionRepository;
        this.complaintRepository = complaintRepository;
    }

    @Transactional
    public ReportSummary buildSummary() {
        List<Product> products = productRepository.findAll();
        List<Batch> batches = batchService.findAll(null);
        List<QualityInspection> inspections = inspectionRepository.findAll();
        List<Complaint> complaints = complaintRepository.findAll();

        ReportSummary summary = new ReportSummary();
        summary.setTotalProducts(products.size());
        summary.setActiveProducts(products.stream().filter(Product::isActive).count());

        summary.setTotalBatches(batches.size());
        summary.setPendingBatches(batches.stream().filter(b -> b.getStatus() == BatchStatus.PENDING_INSPECTION).count());
        summary.setApprovedBatches(batches.stream().filter(b -> b.getStatus() == BatchStatus.APPROVED).count());
        summary.setRejectedBatches(batches.stream().filter(b -> b.getStatus() == BatchStatus.REJECTED).count());
        summary.setExpiredBatches(batches.stream().filter(b -> b.getStatus() == BatchStatus.EXPIRED).count());
        summary.setReleasedBatches(batches.stream().filter(b -> b.getDistributionStatus() == DistributionStatus.RELEASED).count());

        long passed = inspections.stream().filter(i -> i.getResult() == InspectionResult.PASSED).count();
        long failed = inspections.stream().filter(i -> i.getResult() == InspectionResult.FAILED).count();
        summary.setTotalInspections(inspections.size());
        summary.setPassedInspections(passed);
        summary.setFailedInspections(failed);
        double rate = inspections.isEmpty() ? 0.0 : Math.round((passed * 1000.0) / inspections.size()) / 10.0;
        summary.setInspectionPassRate(rate);

        summary.setTotalComplaints(complaints.size());
        summary.setOpenComplaints(complaints.stream().filter(c -> c.getStatus() != ComplaintStatus.RESOLVED).count());

        Map<String, Long> byCategory = batches.stream()
                .collect(Collectors.groupingBy(b -> b.getProduct().getCategory(), LinkedHashMap::new, Collectors.counting()));
        summary.setBatchesByCategory(byCategory);

        Map<String, Long> bySeverity = complaints.stream()
                .collect(Collectors.groupingBy(c -> c.getSeverity().name(), LinkedHashMap::new, Collectors.counting()));
        summary.setComplaintsBySeverity(bySeverity);

        return summary;
    }

    @Transactional
    public String exportBatchesCsv() {
        List<Batch> batches = batchService.findAll(null);
        StringBuilder sb = new StringBuilder();
        sb.append("Batch Number,Product Code,Medicine Name,Quantity,Mfg Date,Expiry Date,Facility,Status,Distribution,Last Inspected By\n");
        batches.forEach(b -> sb.append(escapeCsv(b.getBatchNumber())).append(',')
                .append(escapeCsv(b.getProduct().getProductCode())).append(',')
                .append(escapeCsv(b.getProduct().getName())).append(',')
                .append(b.getQuantity()).append(',')
                .append(b.getManufacturingDate()).append(',')
                .append(b.getExpiryDate()).append(',')
                .append(escapeCsv(b.getFacility())).append(',')
                .append(b.getStatus().name()).append(',')
                .append(b.getDistributionStatus().name()).append(',')
                .append(escapeCsv(b.getLastInspectedBy() != null ? b.getLastInspectedBy() : "-"))
                .append('\n'));
        return sb.toString();
    }

    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        String escaped = value.replace("\"", "\"\"");
        if (escaped.contains(",") || escaped.contains("\"") || escaped.contains("\n")) {
            return "\"" + escaped + "\"";
        }
        return escaped;
    }
}
