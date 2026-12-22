package com.pharmatrack.controller;

import com.pharmatrack.dto.ComplaintRequest;
import com.pharmatrack.dto.ComplaintStatusRequest;
import com.pharmatrack.model.Complaint;
import com.pharmatrack.model.Role;
import com.pharmatrack.model.User;
import com.pharmatrack.service.AuthService;
import com.pharmatrack.service.ComplaintService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/complaints")
public class ComplaintController {

    private final ComplaintService complaintService;
    private final AuthService authService;

    public ComplaintController(ComplaintService complaintService, AuthService authService) {
        this.complaintService = complaintService;
        this.authService = authService;
    }

    @GetMapping
    public List<Complaint> list(HttpServletRequest request) {
        authService.resolveCurrentUser(request);
        return complaintService.findAll();
    }

    @PostMapping
    public ResponseEntity<Complaint> create(@Valid @RequestBody ComplaintRequest req, HttpServletRequest request) {
        User actor = authService.requireRole(request, Role.ADMIN, Role.INSPECTOR);
        return ResponseEntity.status(HttpStatus.CREATED).body(complaintService.create(req, actor));
    }

    @PutMapping("/{id}/status")
    public Complaint updateStatus(@PathVariable Long id,
                                  @Valid @RequestBody ComplaintStatusRequest req,
                                  HttpServletRequest request) {
        User actor = authService.requireRole(request, Role.ADMIN, Role.INSPECTOR);
        return complaintService.updateStatus(id, req, actor);
    }
}
