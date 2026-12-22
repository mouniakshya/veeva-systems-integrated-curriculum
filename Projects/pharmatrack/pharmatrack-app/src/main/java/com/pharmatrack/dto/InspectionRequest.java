package com.pharmatrack.dto;

import com.pharmatrack.model.InspectionResult;
import jakarta.validation.constraints.NotNull;

public class InspectionRequest {
    @NotNull(message = "Batch is required")
    private Long batchId;

    @NotNull(message = "Inspection result is required")
    private InspectionResult result;

    private boolean potencyPass = true;
    private boolean packagingPass = true;
    private boolean visualPass = true;
    private String remarks;

    public Long getBatchId() { return batchId; }
    public void setBatchId(Long batchId) { this.batchId = batchId; }

    public InspectionResult getResult() { return result; }
    public void setResult(InspectionResult result) { this.result = result; }

    public boolean isPotencyPass() { return potencyPass; }
    public void setPotencyPass(boolean potencyPass) { this.potencyPass = potencyPass; }

    public boolean isPackagingPass() { return packagingPass; }
    public void setPackagingPass(boolean packagingPass) { this.packagingPass = packagingPass; }

    public boolean isVisualPass() { return visualPass; }
    public void setVisualPass(boolean visualPass) { this.visualPass = visualPass; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}
