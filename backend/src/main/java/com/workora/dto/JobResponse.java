package com.workora.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record JobResponse(
    Long id,
    Long employerId,
    String employerName,
    String title,
    String category,
    String description,
    String location,
    String jobType,
    BigDecimal hourlyRate,
    String duration,
    String shifts,
    String requiredSkills,
    String status,
    LocalDateTime createdAt
) {}