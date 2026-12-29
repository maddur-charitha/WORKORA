package com.workora.service;

import com.workora.dto.*;
import com.workora.model.*;
import com.workora.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;

@Service
public class JobApplicationService {

    private final JobApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final UserRepository userRepository;

    public JobApplicationService(
            JobApplicationRepository applicationRepository,
            JobRepository jobRepository,
            UserRepository userRepository
    ) {
        this.applicationRepository = applicationRepository;
        this.jobRepository = jobRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public ApplicationResponse apply(
            Long workerId,
            ApplicationRequest request
    ) {

        Job job = jobRepository.findById(request.jobId())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Job not found"
                        )
                );

        if (!"OPEN".equals(job.getStatus())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "This job is closed"
            );
        }

        if (applicationRepository
                .existsByWorker_IdAndJob_Id(
                        workerId,
                        job.getId()
                )) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "You already applied for this job"
            );
        }

        User worker = userRepository.findById(workerId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Worker not found"
                        )
                );

        JobApplication application = new JobApplication();

        application.setJob(job);
        application.setWorker(worker);
        application.setCoverNote(request.coverNote());
        application.setStatus("APPLIED");

        return toResponse(
                applicationRepository.save(application)
        );
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> getWorkerApplications(
            Long workerId,
            Long currentUserId
    ) {

        if (!workerId.equals(currentUserId)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Access denied"
            );
        }

        return applicationRepository
                .findByWorker_Id(workerId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> getEmployerApplications(
            Long employerId,
            Long currentUserId
    ) {

        if (!employerId.equals(currentUserId)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Access denied"
            );
        }

        return applicationRepository
                .findByJob_Employer_Id(employerId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public ApplicationResponse updateStatus(
            Long applicationId,
            Long employerId,
            String status
    ) {

        JobApplication application =
                applicationRepository.findById(applicationId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Application not found"
                        )
                );

        if (!application.getJob().getEmployer()
                .getId().equals(employerId)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Access denied"
            );
        }

        Set<String> allowedStatuses = Set.of(
                "APPLIED",
                "UNDER_REVIEW",
                "SHORTLISTED",
                "HIRED",
                "REJECTED"
        );

        if (!allowedStatuses.contains(status)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid application status"
            );
        }

        application.setStatus(status);

        return toResponse(
                applicationRepository.save(application)
        );
    }

    public ApplicationResponse toResponse(
            JobApplication application
    ) {

        return new ApplicationResponse(
                application.getId(),
                application.getJob().getId(),
                application.getWorker().getId(),
                application.getJob().getEmployer().getId(),
                application.getWorker().getFullName(),
                application.getJob().getTitle(),
                application.getStatus(),
                application.getCoverNote(),
                application.getAppliedAt()
        );
    }
}