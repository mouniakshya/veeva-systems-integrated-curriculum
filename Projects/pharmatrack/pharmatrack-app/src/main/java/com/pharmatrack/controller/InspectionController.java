package com.pharmatrack.controller;

import com.pharmatrack.dto.InspectionRequest;
import com.pharmatrack.model.QualityInspection;
import com.pharmatrack.model.Role;
import com.pharmatrack.model.User;
import com.pharmatrack.service.AuthService;
import com.pharmatrack.service.InspectionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inspections")
public class InspectionController {

    private final InspectionService inspectionService;
    private final AuthService authService;

    public InspectionController(InspectionService inspectionService, AuthService authService) {
        this.inspectionService = inspectionService;
        this.authService = authService;
    }

    @GetMapping
    public List<QualityInspection> list(HttpServletRequest request) {
        authService.resolveCurrentUser(request);
        return inspectionService.findAll();
    }

    @PostMapping
    public ResponseEntity<QualityInspection> submit(@Valid @RequestBody InspectionRequest req, HttpServletRequest request) {
        User inspector = authService.requireRole(request, Role.INSPECTOR);
        return ResponseEntity.status(HttpStatus.CREATED).body(inspectionService.submitInspection(req, inspector));
    }
}
