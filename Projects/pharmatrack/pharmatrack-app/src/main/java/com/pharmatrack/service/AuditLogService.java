package com.pharmatrack.service;

import com.pharmatrack.model.AuditLog;
import com.pharmatrack.model.User;
import com.pharmatrack.repository.AuditLogRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void record(User actor, String entityType, String entityRef, String action,
                       String previousValue, String newValue, String details) {
        String username = actor != null ? actor.getUsername() : "system";
        String role = actor != null ? actor.getRole().name() : "SYSTEM";
        AuditLog entry = new AuditLog(username, role, entityType, entityRef, action, previousValue, newValue, details);
        auditLogRepository.save(entry);
    }

    public List<AuditLog> findAll() {
        return auditLogRepository.findAllByOrderByCreatedAtDesc();
    }
}
