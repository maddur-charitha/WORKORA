package com.workora.controller;

import com.workora.dto.*;
import com.workora.service.ReportService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReportResponse createReport(
            @Valid @RequestBody ReportRequest request,
            Authentication authentication
    ) {

        return reportService.createReport(
                Long.valueOf(authentication.getName()),
                request
        );
    }
}