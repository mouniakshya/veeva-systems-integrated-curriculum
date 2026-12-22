package com.pharmatrack.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "quality_inspections")
public class QualityInspection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "batch_id", nullable = false)
    private Batch batch;

    @Column(name = "inspector_username", nullable = false, length = 60)
    private String inspectorUsername;

    @Column(name = "inspector_name", nullable = false, length = 120)
    private String inspectorName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private InspectionResult result;

    @Column(name = "potency_pass", nullable = false)
    private boolean potencyPass;

    @Column(name = "packaging_pass", nullable = false)
    private boolean packagingPass;

    @Column(name = "visual_pass", nullable = false)
    private boolean visualPass;

    @Column(length = 500)
    private String remarks;

    @Column(name = "inspected_at", nullable = false)
    private LocalDateTime inspectedAt;

    public QualityInspection() {
    }

    @PrePersist
    protected void onCreate() {
        if (this.inspectedAt == null) {
            this.inspectedAt = LocalDateTime.now();
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Batch getBatch() { return batch; }
    public void setBatch(Batch batch) { this.batch = batch; }

    public String getInspectorUsername() { return inspectorUsername; }
    public void setInspectorUsername(String inspectorUsername) { this.inspectorUsername = inspectorUsername; }

    public String getInspectorName() { return inspectorName; }
    public void setInspectorName(String inspectorName) { this.inspectorName = inspectorName; }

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

    public LocalDateTime getInspectedAt() { return inspectedAt; }
    public void setInspectedAt(LocalDateTime inspectedAt) { this.inspectedAt = inspectedAt; }
}
