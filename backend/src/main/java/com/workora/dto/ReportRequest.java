package com.workora.dto;

import jakarta.validation.constraints.*;

public record ReportRequest(

    @NotNull
    @Positive
    Long jobId,

    @NotBlank
    @Size(max = 2000)
    String description

) {}