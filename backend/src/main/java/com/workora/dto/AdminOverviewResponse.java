package com.workora.dto;

import java.util.List;

public record AdminOverviewResponse(
    List<UserResponse> users,
    List<WorkerProfileResponse> profiles,
    List<JobResponse> jobs,
    List<ApplicationResponse> applications,
    List<ReportResponse> reports
) {}