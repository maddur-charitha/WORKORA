package com.workora.controller;

import com.workora.dto.*;
import com.workora.service.WorkerProfileService;

import jakarta.validation.Valid;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/worker-profiles")
public class WorkerProfileController {

    private final WorkerProfileService service;

    public WorkerProfileController(
            WorkerProfileService service
    ) {
        this.service = service;
    }

    @GetMapping("/{userId}")
    public WorkerProfileResponse getProfile(
            @PathVariable Long userId,
            Authentication authentication
    ) {

        Long currentUserId =
                Long.valueOf(authentication.getName());

        return service.getProfile(
                userId,
                currentUserId
        );
    }

    @PostMapping
    public WorkerProfileResponse saveProfile(
            @Valid @RequestBody WorkerProfileRequest request,
            Authentication authentication
    ) {

        Long userId =
                Long.valueOf(authentication.getName());

        return service.saveProfile(userId, request);
    }
}