package com.workora.controller;

import com.workora.dto.*;
import com.workora.service.JobApplicationService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
public class JobApplicationController {

    private final JobApplicationService service;

    public JobApplicationController(
            JobApplicationService service
    ) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApplicationResponse apply(
            @Valid @RequestBody ApplicationRequest request,
            Authentication authentication
    ) {

        return service.apply(
                Long.valueOf(authentication.getName()),
                request
        );
    }

    @GetMapping("/worker/{workerId}")
    public List<ApplicationResponse> getWorkerApplications(
            @PathVariable Long workerId,
            Authentication authentication
    ) {

        return service.getWorkerApplications(
                workerId,
                Long.valueOf(authentication.getName())
        );
    }

    @GetMapping("/employer/{employerId}")
    public List<ApplicationResponse> getEmployerApplications(
            @PathVariable Long employerId,
            Authentication authentication
    ) {

        return service.getEmployerApplications(
                employerId,
                Long.valueOf(authentication.getName())
        );
    }

    @PatchMapping("/{id}/status")
    public ApplicationResponse updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusRequest request,
            Authentication authentication
    ) {

        return service.updateStatus(
                id,
                Long.valueOf(authentication.getName()),
                request.status()
        );
    }
}