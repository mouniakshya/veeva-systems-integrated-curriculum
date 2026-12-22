package com.pharmatrack.controller;

import com.pharmatrack.dto.BatchRequest;
import com.pharmatrack.model.Batch;
import com.pharmatrack.model.BatchStatus;
import com.pharmatrack.model.Role;
import com.pharmatrack.model.User;
import com.pharmatrack.service.AuthService;
import com.pharmatrack.service.BatchService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/batches")
public class BatchController {

    private final BatchService batchService;
    private final AuthService authService;

    public BatchController(BatchService batchService, AuthService authService) {
        this.batchService = batchService;
        this.authService = authService;
    }

    @GetMapping
    public List<Batch> list(@RequestParam(required = false) BatchStatus status, HttpServletRequest request) {
        authService.resolveCurrentUser(request);
        return batchService.findAll(status);
    }

    @GetMapping("/{id}")
    public Batch getById(@PathVariable Long id, HttpServletRequest request) {
        authService.resolveCurrentUser(request);
        return batchService.findById(id);
    }

    @PostMapping
    public ResponseEntity<Batch> create(@Valid @RequestBody BatchRequest req, HttpServletRequest request) {
        User admin = authService.requireRole(request, Role.ADMIN);
        return ResponseEntity.status(HttpStatus.CREATED).body(batchService.create(req, admin));
    }

    @PostMapping("/{id}/distribute")
    public Batch distribute(@PathVariable Long id, HttpServletRequest request) {
        User admin = authService.requireRole(request, Role.ADMIN, Role.INSPECTOR);
        return batchService.releaseForDistribution(id, admin);
    }
}
