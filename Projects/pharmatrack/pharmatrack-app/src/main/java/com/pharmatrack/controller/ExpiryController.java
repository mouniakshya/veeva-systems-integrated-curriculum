package com.pharmatrack.controller;

import com.pharmatrack.dto.ExpiryOverview;
import com.pharmatrack.model.Batch;
import com.pharmatrack.model.Role;
import com.pharmatrack.model.User;
import com.pharmatrack.service.AuthService;
import com.pharmatrack.service.ExpiryService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/expiry")
public class ExpiryController {

    private final ExpiryService expiryService;
    private final AuthService authService;

    public ExpiryController(ExpiryService expiryService, AuthService authService) {
        this.expiryService = expiryService;
        this.authService = authService;
    }

    @GetMapping
    public ExpiryOverview overview(@RequestParam(defaultValue = "30") int days, HttpServletRequest request) {
        authService.resolveCurrentUser(request);
        return expiryService.getExpiryOverview(days);
    }

    @PostMapping("/{batchId}/quarantine")
    public Batch quarantine(@PathVariable Long batchId, HttpServletRequest request) {
        User actor = authService.requireRole(request, Role.ADMIN, Role.INSPECTOR);
        return expiryService.quarantineBatch(batchId, actor);
    }
}
