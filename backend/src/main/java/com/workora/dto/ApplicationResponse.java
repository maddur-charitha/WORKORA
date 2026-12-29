package com.workora.dto;

import java.time.LocalDateTime;

public record ApplicationResponse(
    Long id,
    Long jobId,
    Long workerId,
    Long employerId,
    String workerName,
    String jobTitle,
    String status,
    String coverNote,
    LocalDateTime appliedAt
) {}