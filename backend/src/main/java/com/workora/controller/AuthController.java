package com.workora.controller;

import com.workora.dto.*;
import com.workora.service.AuthService;
import com.workora.security.TokenService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    private final TokenService tokenService;

    public AuthController(
            AuthService authService,
            TokenService tokenService
    ) {
        this.authService = authService;
        this.tokenService = tokenService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(
            @Valid @RequestBody RegisterRequest request
    ) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(
            @Valid @RequestBody LoginRequest request
    ) {
        return authService.login(request);
    }

    @PostMapping("/logout")
    public Map<String, Object> logout(
            @RequestHeader("Authorization") String header
    ) {

        if (header.startsWith("Bearer ")) {
            tokenService.revokeToken(header.substring(7));
        }

        return Map.of(
                "success", true,
                "message", "Logged out"
        );
    }
}