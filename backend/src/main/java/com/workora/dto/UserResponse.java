package com.workora.dto;

public record UserResponse(
    Long id,
    String fullName,
    String email,
    String phone,
    String role,
    String companyName,
    String companySize,
    String status
) {}
