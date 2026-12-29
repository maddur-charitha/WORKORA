package com.workora.dto;

import jakarta.validation.constraints.*;

public record ApplicationRequest(

    @NotNull
    @Positive
    Long jobId,

    @Size(max = 1000)
    String coverNote

) {}