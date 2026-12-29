package com.workora.service;

import com.workora.dto.*;
import com.workora.model.*;
import com.workora.repository.*;
import com.workora.security.TokenService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final WorkerProfileRepository profileRepository;
    private final JobRepository jobRepository;
    private final JobApplicationRepository applicationRepository;
    private final ReportRepository reportRepository;

    private final WorkerProfileService profileService;
    private final JobService jobService;
    private final JobApplicationService applicationService;
    private final ReportService reportService;
    private final TokenService tokenService;

    public AdminService(
            UserRepository userRepository,
            WorkerProfileRepository profileRepository,
            JobRepository jobRepository,
            JobApplicationRepository applicationRepository,
            ReportRepository reportRepository,
            WorkerProfileService profileService,
            JobService jobService,
            JobApplicationService applicationService,
            ReportService reportService,
            TokenService tokenService
    ) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
        this.reportRepository = reportRepository;
        this.profileService = profileService;
        this.jobService = jobService;
        this.applicationService = applicationService;
        this.reportService = reportService;
        this.tokenService = tokenService;
    }

    @Transactional(readOnly = true)
    public AdminOverviewResponse getOverview() {

        return new AdminOverviewResponse(

                userRepository.findAll()
                        .stream()
                        .map(this::toUserResponse)
                        .toList(),

                profileRepository.findAll()
                        .stream()
                        .map(profileService::toResponse)
                        .toList(),

                jobRepository.findAll()
                        .stream()
                        .map(jobService::toResponse)
                        .toList(),

                applicationRepository.findAll()
                        .stream()
                        .map(applicationService::toResponse)
                        .toList(),

                reportRepository.findAll()
                        .stream()
                        .map(reportService::toResponse)
                        .toList()
        );
    }

    @Transactional
    public UserResponse updateUserStatus(
            Long id,
            String status
    ) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "User not found"
                        )
                );

        if ("admin".equals(user.getRole())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Administrator accounts cannot be modified"
            );
        }

        if (!"ACTIVE".equals(status) &&
                !"SUSPENDED".equals(status)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid account status"
            );
        }

        user.setStatus(status);

        User savedUser = userRepository.save(user);

        if ("SUSPENDED".equals(status)) {
            tokenService.revokeUserTokens(id);
        }

        return toUserResponse(savedUser);
    }

    @Transactional
    public JobResponse moderateJob(
            Long id,
            String status
    ) {

        Job job = jobRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Job not found"
                        )
                );

        if (!"OPEN".equals(status) &&
                !"CLOSED".equals(status)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid job status"
            );
        }

        job.setStatus(status);
        job.setAdminClosed("CLOSED".equals(status));

        return jobService.toResponse(
                jobRepository.save(job)
        );
    }

    @Transactional
    public ReportResponse resolveReport(Long id) {

        Report report = reportRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Report not found"
                        )
                );

        report.setStatus("RESOLVED");

        return reportService.toResponse(
                reportRepository.save(report)
        );
    }

    private UserResponse toUserResponse(User user) {

        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getRole(),
                user.getCompanyName(),
                user.getCompanySize(),
                user.getStatus()
        );
    }
}