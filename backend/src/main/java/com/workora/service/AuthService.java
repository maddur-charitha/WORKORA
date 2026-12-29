package com.workora.service;

import com.workora.dto.*;
import com.workora.model.User;
import com.workora.model.WorkerProfile;
import com.workora.repository.UserRepository;
import com.workora.repository.WorkerProfileRepository;
import com.workora.security.TokenService;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
public class AuthService {

    private final UserRepository userRepository;

    private final WorkerProfileRepository profileRepository;

    private final PasswordEncoder passwordEncoder;

    private final TokenService tokenService;

    public AuthService(
            UserRepository userRepository,
            WorkerProfileRepository profileRepository,
            PasswordEncoder passwordEncoder,
            TokenService tokenService
    ) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (!"worker".equals(request.role()) &&
                !"employer".equals(request.role())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid registration role"
            );
        }

        if (userRepository.existsByEmail(email)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already registered"
            );
        }

        if (request.password()
                .getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password is too long"
            );
        }

        if ("employer".equals(request.role()) &&
                (request.companyName() == null ||
                 request.companyName().isBlank())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Company name is required"
            );
        }

        User user = new User();

        user.setFullName(request.fullName().trim());

        user.setEmail(email);

        user.setPasswordHash(
                passwordEncoder.encode(request.password())
        );

        user.setPhone(request.phone());

        user.setRole(request.role());

        user.setStatus("ACTIVE");

        if ("employer".equals(request.role())) {

            user.setCompanyName(request.companyName());

            user.setCompanySize(request.companySize());
        }

        User savedUser = userRepository.save(user);

        if ("worker".equals(savedUser.getRole())) {

            WorkerProfile profile = new WorkerProfile();

            profile.setUser(savedUser);

            profileRepository.save(profile);
        }

        String token = tokenService.generateToken(
                savedUser.getId()
        );

        return new AuthResponse(
                true,
                "Registration successful",
                token,
                toUserResponse(savedUser)
        );
    }

    public AuthResponse login(LoginRequest request) {

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        invalidCredentials()
                );

        if (!passwordEncoder.matches(
                request.password(),
                user.getPasswordHash()
        )) {
            throw invalidCredentials();
        }

        if (!request.role().equals(user.getRole())) {
            throw invalidCredentials();
        }

        if (!"ACTIVE".equals(user.getStatus())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Account is not active"
            );
        }

        String token = tokenService.generateToken(
                user.getId()
        );

        return new AuthResponse(
                true,
                "Login successful",
                token,
                toUserResponse(user)
        );
    }

    private ResponseStatusException invalidCredentials() {

        return new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Invalid login credentials"
        );
    }

    private UserResponse toUserResponse(User user) {

        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getRole(),
                user.getCompanyName(),
                user.getCompanySize(),
                user.getStatus()
        );
    }
}