package com.workora.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record WorkerProfileRequest(
    Long userId,

    @NotBlank String title,
    @NotBlank String location,
    @NotBlank String skills,
    @NotBlank String experience,
    @NotBlank String availability,

    @DecimalMin("0.0")
    BigDecimal hourlyRate,

    @Size(max = 1000)
    String bio
) {}