package com.workora.dto;

import jakarta.validation.constraints.*;

public record LoginRequest(
    @NotBlank @Email String email,
    @NotBlank String password,
    @NotBlank @Pattern(regexp = "worker|employer|admin") String role
) {}
