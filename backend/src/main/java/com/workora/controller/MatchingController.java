package com.workora.controller;

import com.workora.dto.MatchResponse;
import com.workora.service.MatchingService;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/matching")
public class MatchingController {

    private final MatchingService matchingService;

    public MatchingController(
            MatchingService matchingService
    ) {
        this.matchingService = matchingService;
    }

    @GetMapping("/job/{jobId}")
    public List<MatchResponse> getRecommendedWorkers(
            @PathVariable Long jobId,
            Authentication authentication
    ) {

        Long employerId =
                Long.valueOf(authentication.getName());

        return matchingService.getRecommendedWorkers(
                jobId,
                employerId
        );
    }
}