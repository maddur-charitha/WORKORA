package com.workora.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record JobRequest(

    @NotBlank String title,

    @NotBlank String category,

    @NotBlank
    @Size(max = 2000)
    String description,

    @NotBlank String location,

    @NotBlank String jobType,

    @NotNull
    @DecimalMin("1.0")
    BigDecimal hourlyRate,

    @NotBlank String duration,

    @NotBlank String shifts,

    @NotBlank
    @Size(max = 1000)
    String requiredSkills

) {}