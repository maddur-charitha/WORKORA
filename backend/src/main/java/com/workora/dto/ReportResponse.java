package com.workora.dto;

import java.time.LocalDateTime;

public record ReportResponse(
    Long id,
    Long jobId,
    Long reporterId,
    String subject,
    String description,
    String status,
    LocalDateTime createdAt
) {}