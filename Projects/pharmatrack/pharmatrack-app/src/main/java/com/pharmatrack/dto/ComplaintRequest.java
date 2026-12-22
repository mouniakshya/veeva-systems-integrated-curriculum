package com.pharmatrack.dto;

import com.pharmatrack.model.ComplaintSeverity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ComplaintRequest {
    @NotNull(message = "Product is required")
    private Long productId;

    private Long batchId;

    @NotNull(message = "Severity is required")
    private ComplaintSeverity severity;

    @NotBlank(message = "Reporter name is required")
    private String reportedBy;

    @NotBlank(message = "Description is required")
    private String description;

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public Long getBatchId() { return batchId; }
    public void setBatchId(Long batchId) { this.batchId = batchId; }

    public ComplaintSeverity getSeverity() { return severity; }
    public void setSeverity(ComplaintSeverity severity) { this.severity = severity; }

    public String getReportedBy() { return reportedBy; }
    public void setReportedBy(String reportedBy) { this.reportedBy = reportedBy; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
