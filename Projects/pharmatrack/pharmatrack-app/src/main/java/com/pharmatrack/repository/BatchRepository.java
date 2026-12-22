package com.pharmatrack.repository;

import com.pharmatrack.model.Batch;
import com.pharmatrack.model.BatchStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface BatchRepository extends JpaRepository<Batch, Long> {
    Optional<Batch> findByBatchNumberIgnoreCase(String batchNumber);
    boolean existsByBatchNumberIgnoreCase(String batchNumber);
    boolean existsByProductId(Long productId);
    List<Batch> findAllByOrderByIdDesc();
    List<Batch> findByStatusOrderByIdDesc(BatchStatus status);
}
