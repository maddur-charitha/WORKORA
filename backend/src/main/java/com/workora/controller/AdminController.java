package com.workora.controller;

import com.workora.dto.*;
import com.workora.service.AdminService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/overview")
    public AdminOverviewResponse getOverview() {

        return adminService.getOverview();
    }

    @PatchMapping("/users/{id}/status")
    public UserResponse updateUserStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusRequest request
    ) {

        return adminService.updateUserStatus(
                id,
                request.status()
        );
    }

    @PatchMapping("/jobs/{id}/status")
    public JobResponse moderateJob(
            @PathVariable Long id,
            @Valid @RequestBody StatusRequest request
    ) {

        return adminService.moderateJob(
                id,
                request.status()
        );
    }

    @PatchMapping("/reports/{id}/resolve")
    public ReportResponse resolveReport(
            @PathVariable Long id
    ) {

        return adminService.resolveReport(id);
    }
}