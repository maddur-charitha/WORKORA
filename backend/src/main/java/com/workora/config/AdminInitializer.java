package com.workora.config;

import com.workora.model.User;
import com.workora.repository.UserRepository;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Configuration
public class AdminInitializer {

    @Bean
    public ApplicationRunner initializeAdmin(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {

        return args -> {

            String email = System.getenv(
                    "WORKORA_ADMIN_EMAIL"
            );

            String password = System.getenv(
                    "WORKORA_ADMIN_PASSWORD"
            );

            if (email == null && password == null) {
                return;
            }

            if (email == null || email.isBlank() ||
                    password == null || password.isBlank()) {

                throw new IllegalStateException(
                        "Admin credentials are incomplete"
                );
            }

            email = email.trim()
                    .toLowerCase(Locale.ROOT);

            User existing = userRepository
                    .findByEmail(email)
                    .orElse(null);

            if (existing != null) {

                if (!"admin".equals(existing.getRole())) {

                    throw new IllegalStateException(
                            "Admin email belongs to another user"
                    );
                }

                return;
            }

            if (password.length() < 12 ||
                    password.getBytes(
                        StandardCharsets.UTF_8
                    ).length > 72) {

                throw new IllegalStateException(
                        "Invalid admin password length"
                );
            }

            User admin = new User();

            admin.setFullName("Workora Administrator");
            admin.setEmail(email);
            admin.setPasswordHash(
                    passwordEncoder.encode(password)
            );

            admin.setRole("admin");
            admin.setStatus("ACTIVE");

            userRepository.save(admin);

            System.out.println(
                    "Administrator account created successfully"
            );
        };
    }
}