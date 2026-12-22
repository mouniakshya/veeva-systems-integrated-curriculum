package com.pharmatrack.controller;

import com.pharmatrack.dto.ReportSummary;
import com.pharmatrack.service.AuthService;
import com.pharmatrack.service.ReportService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;
    private final AuthService authService;

    public ReportController(ReportService reportService, AuthService authService) {
        this.reportService = reportService;
        this.authService = authService;
    }

    @GetMapping("/summary")
    public ReportSummary summary(HttpServletRequest request) {
        authService.resolveCurrentUser(request);
        return reportService.buildSummary();
    }

    @GetMapping("/export")
    public ResponseEntity<String> exportCsv(HttpServletRequest request) {
        authService.resolveCurrentUser(request);
        String csv = reportService.exportBatchesCsv();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=pharmatrack-batch-report.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv);
    }
}
