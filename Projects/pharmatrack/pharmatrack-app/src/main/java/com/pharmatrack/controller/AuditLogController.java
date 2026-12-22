package com.pharmatrack.controller;

import com.pharmatrack.model.AuditLog;
import com.pharmatrack.service.AuditLogService;
import com.pharmatrack.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/audit-logs")
public class AuditLogController {

    private final AuditLogService auditLogService;
    private final AuthService authService;

    public AuditLogController(AuditLogService auditLogService, AuthService authService) {
        this.auditLogService = auditLogService;
        this.authService = authService;
    }

    @GetMapping
    public List<AuditLog> list(HttpServletRequest request) {
        authService.resolveCurrentUser(request);
        return auditLogService.findAll();
    }
}
