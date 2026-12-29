package com.workora.controller;

import com.workora.dto.*;
import com.workora.service.JobService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

    private final JobService service;

    public JobController(JobService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public JobResponse createJob(
            @Valid @RequestBody JobRequest request,
            Authentication authentication
    ) {

        return service.createJob(
                Long.valueOf(authentication.getName()),
                request
        );
    }

    @GetMapping
    public List<JobResponse> getOpenJobs() {
        return service.getOpenJobs();
    }

    @GetMapping("/{id}")
    public JobResponse getJob(
            @PathVariable Long id
    ) {
        return service.getJob(id);
    }

    @GetMapping("/employer/{employerId}")
    public List<JobResponse> getEmployerJobs(
            @PathVariable Long employerId,
            Authentication authentication
    ) {

        return service.getEmployerJobs(
                employerId,
                Long.valueOf(authentication.getName())
        );
    }

    @PutMapping("/{id}")
    public JobResponse updateJob(
            @PathVariable Long id,
            @Valid @RequestBody JobRequest request,
            Authentication authentication
    ) {

        return service.updateJob(
                id,
                Long.valueOf(authentication.getName()),
                request
        );
    }

    @PatchMapping("/{id}/status")
    public JobResponse updateStatus(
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