package com.pharmatrack.dto;

import java.util.Map;

public class ReportSummary {
    private long totalProducts;
    private long activeProducts;
    private long totalBatches;
    private long pendingBatches;
    private long approvedBatches;
    private long rejectedBatches;
    private long expiredBatches;
    private long releasedBatches;
    private long totalInspections;
    private long passedInspections;
    private long failedInspections;
    private double inspectionPassRate;
    private long totalComplaints;
    private long openComplaints;
    private Map<String, Long> batchesByCategory;
    private Map<String, Long> complaintsBySeverity;

    public long getTotalProducts() { return totalProducts; }
    public void setTotalProducts(long totalProducts) { this.totalProducts = totalProducts; }

    public long getActiveProducts() { return activeProducts; }
    public void setActiveProducts(long activeProducts) { this.activeProducts = activeProducts; }

    public long getTotalBatches() { return totalBatches; }
    public void setTotalBatches(long totalBatches) { this.totalBatches = totalBatches; }

    public long getPendingBatches() { return pendingBatches; }
    public void setPendingBatches(long pendingBatches) { this.pendingBatches = pendingBatches; }

    public long getApprovedBatches() { return approvedBatches; }
    public void setApprovedBatches(long approvedBatches) { this.approvedBatches = approvedBatches; }

    public long getRejectedBatches() { return rejectedBatches; }
    public void setRejectedBatches(long rejectedBatches) { this.rejectedBatches = rejectedBatches; }

    public long getExpiredBatches() { return expiredBatches; }
    public void setExpiredBatches(long expiredBatches) { this.expiredBatches = expiredBatches; }

    public long getReleasedBatches() { return releasedBatches; }
    public void setReleasedBatches(long releasedBatches) { this.releasedBatches = releasedBatches; }

    public long getTotalInspections() { return totalInspections; }
    public void setTotalInspections(long totalInspections) { this.totalInspections = totalInspections; }

    public long getPassedInspections() { return passedInspections; }
    public void setPassedInspections(long passedInspections) { this.passedInspections = passedInspections; }

    public long getFailedInspections() { return failedInspections; }
    public void setFailedInspections(long failedInspections) { this.failedInspections = failedInspections; }

    public double getInspectionPassRate() { return inspectionPassRate; }
    public void setInspectionPassRate(double inspectionPassRate) { this.inspectionPassRate = inspectionPassRate; }

    public long getTotalComplaints() { return totalComplaints; }
    public void setTotalComplaints(long totalComplaints) { this.totalComplaints = totalComplaints; }

    public long getOpenComplaints() { return openComplaints; }
    public void setOpenComplaints(long openComplaints) { this.openComplaints = openComplaints; }

    public Map<String, Long> getBatchesByCategory() { return batchesByCategory; }
    public void setBatchesByCategory(Map<String, Long> batchesByCategory) { this.batchesByCategory = batchesByCategory; }

    public Map<String, Long> getComplaintsBySeverity() { return complaintsBySeverity; }
    public void setComplaintsBySeverity(Map<String, Long> complaintsBySeverity) { this.complaintsBySeverity = complaintsBySeverity; }
}
