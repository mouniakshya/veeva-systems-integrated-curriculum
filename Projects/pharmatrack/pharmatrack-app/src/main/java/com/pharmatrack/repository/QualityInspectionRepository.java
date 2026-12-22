package com.pharmatrack.repository;

import com.pharmatrack.model.QualityInspection;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface QualityInspectionRepository extends JpaRepository<QualityInspection, Long> {
    List<QualityInspection> findAllByOrderByInspectedAtDesc();
    List<QualityInspection> findByBatchIdOrderByInspectedAtDesc(Long batchId);
}
