package com.workora.service;

import com.workora.dto.*;
import com.workora.model.*;
import com.workora.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ReportService {

    private final ReportRepository reportRepository;
    private final JobRepository jobRepository;
    private final UserRepository userRepository;

    public ReportService(
            ReportRepository reportRepository,
            JobRepository jobRepository,
            UserRepository userRepository
    ) {
        this.reportRepository = reportRepository;
        this.jobRepository = jobRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public ReportResponse createReport(
            Long reporterId,
            ReportRequest request
    ) {

        User reporter = userRepository.findById(reporterId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "User not found"
                        )
                );

        Job job = jobRepository.findById(request.jobId())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Job not found"
                        )
                );

        Report report = new Report();

        report.setReporter(reporter);
        report.setJob(job);
        report.setSubject("Job listing report");
        report.setDescription(request.description());
        report.setStatus("OPEN");

        return toResponse(
                reportRepository.save(report)
        );
    }

    public ReportResponse toResponse(Report report) {

        return new ReportResponse(
                report.getId(),
                report.getJob().getId(),
                report.getReporter().getId(),
                report.getSubject(),
                report.getDescription(),
                report.getStatus(),
                report.getCreatedAt()
        );
    }
}