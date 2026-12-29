package com.workora.dto;

import jakarta.validation.constraints.NotBlank;

public record StatusRequest(
    @NotBlank String status
) {}