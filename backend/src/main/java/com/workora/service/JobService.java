package com.workora.service;

import com.workora.dto.*;
import com.workora.model.*;
import com.workora.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class JobService {

    private final JobRepository jobRepository;
    private final UserRepository userRepository;

    public JobService(
            JobRepository jobRepository,
            UserRepository userRepository
    ) {
        this.jobRepository = jobRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public JobResponse createJob(
            Long employerId,
            JobRequest request
    ) {

        User employer = userRepository
                .findById(employerId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Employer not found"
                        )
                );

        Job job = new Job();

        job.setEmployer(employer);

        updateFields(job, request);

        job.setStatus("OPEN");

        return toResponse(jobRepository.save(job));
    }

    @Transactional(readOnly = true)
    public List<JobResponse> getOpenJobs() {

        return jobRepository.findByStatus("OPEN")
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public JobResponse getJob(Long id) {

        return toResponse(findJob(id));
    }

    @Transactional(readOnly = true)
    public List<JobResponse> getEmployerJobs(
            Long employerId,
            Long currentUserId
    ) {

        if (!employerId.equals(currentUserId)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Access denied"
            );
        }

        return jobRepository
                .findByEmployer_Id(employerId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public JobResponse updateJob(
            Long id,
            Long employerId,
            JobRequest request
    ) {

        Job job = findJob(id);

        checkOwnership(job, employerId);

        updateFields(job, request);

        return toResponse(jobRepository.save(job));
    }

    @Transactional
    public JobResponse updateStatus(
            Long id,
            Long employerId,
            String status
    ) {

        Job job = findJob(id);

        checkOwnership(job, employerId);

        if (!"CLOSED".equals(status) &&
                !"OPEN".equals(status)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid job status"
            );
        }

        if ("OPEN".equals(status) && job.isAdminClosed()) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "This job was closed by an administrator"
            );
        }

        job.setStatus(status);

        return toResponse(jobRepository.save(job));
    }

    private Job findJob(Long id) {

        return jobRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Job not found"
                        )
                );
    }

    private void checkOwnership(
            Job job,
            Long employerId
    ) {

        if (!job.getEmployer().getId()
                .equals(employerId)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You do not own this job"
            );
        }
    }

    private void updateFields(
            Job job,
            JobRequest request
    ) {

        job.setTitle(request.title());
        job.setCategory(request.category());
        job.setDescription(request.description());
        job.setLocation(request.location());
        job.setJobType(request.jobType());
        job.setHourlyRate(request.hourlyRate());
        job.setDuration(request.duration());
        job.setShifts(request.shifts());
        job.setRequiredSkills(request.requiredSkills());
    }

    public JobResponse toResponse(Job job) {

        User employer = job.getEmployer();

        String employerName =
                employer.getCompanyName() != null
                ? employer.getCompanyName()
                : employer.getFullName();

        return new JobResponse(
                job.getId(),
                employer.getId(),
                employerName,
                job.getTitle(),
                job.getCategory(),
                job.getDescription(),
                job.getLocation(),
                job.getJobType(),
                job.getHourlyRate(),
                job.getDuration(),
                job.getShifts(),
                job.getRequiredSkills(),
                job.getStatus(),
                job.getCreatedAt()
        );
    }
}