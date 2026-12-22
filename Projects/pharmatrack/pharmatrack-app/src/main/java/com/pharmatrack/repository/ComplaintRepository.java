package com.pharmatrack.repository;

import com.pharmatrack.model.Complaint;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ComplaintRepository extends JpaRepository<Complaint, Long> {
    List<Complaint> findAllByOrderByCreatedAtDesc();
    boolean existsByComplaintCodeIgnoreCase(String complaintCode);
    boolean existsByProductId(Long productId);
}
