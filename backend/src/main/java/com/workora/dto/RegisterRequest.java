package com.workora.dto;

import jakarta.validation.constraints.*;

public record RegisterRequest(
    @NotBlank String fullName,
    @NotBlank @Email String email,
    @NotBlank @Size(min = 8, max = 72) String password,
    @NotBlank String phone,
    @NotBlank @Pattern(regexp = "worker|employer") String role,
    String companyName,
    String companySize
) {}
