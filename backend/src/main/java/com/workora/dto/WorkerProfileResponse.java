package com.workora.dto;

import java.math.BigDecimal;

public record WorkerProfileResponse(
    Long id,
    Long userId,
    String fullName,
    String title,
    String skills,
    String experience,
    String availability,
    String location,
    BigDecimal hourlyRate,
    String bio
) {}