package com.workora.config;

import com.workora.repository.UserRepository;
import com.workora.security.TokenService;
import com.workora.security.TokenAuthenticationFilter;
import org.springframework.http.HttpMethod;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.config.annotation.web
        .builders.HttpSecurity;

import org.springframework.security.config.http
        .SessionCreationPolicy;

import org.springframework.security.crypto.bcrypt
        .BCryptPasswordEncoder;

import org.springframework.security.crypto.password
        .PasswordEncoder;

import org.springframework.security.web.SecurityFilterChain;

import org.springframework.security.web.authentication
        .UsernamePasswordAuthenticationFilter;

import org.springframework.web.cors.*;

import java.util.List;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            TokenService tokenService,
            UserRepository userRepository
    ) throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .cors(cors -> cors.configurationSource(
                    corsConfigurationSource()
            ))

            .sessionManagement(session ->
                    session.sessionCreationPolicy(
                            SessionCreationPolicy.STATELESS
                    )
            )

            .formLogin(form -> form.disable())

            .httpBasic(basic -> basic.disable())

            .authorizeHttpRequests(auth -> auth

                .requestMatchers(
                    "/api/auth/register",
                    "/api/auth/login"
                ).permitAll()

                .requestMatchers(
                    "/api/auth/logout"
                ).authenticated()

                .requestMatchers(
                    "/api/admin/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                    "/api/worker-profiles/**",
                    "/api/worker-profiles"
                ).hasRole("WORKER")

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/jobs/employer/**"
                ).hasRole("EMPLOYER")

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/jobs",
                    "/api/jobs/*"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.POST,
                    "/api/jobs"
                ).hasRole("EMPLOYER")

                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/jobs/*"
                ).hasRole("EMPLOYER")

                .requestMatchers(
                    HttpMethod.PATCH,
                    "/api/jobs/*/status"
                ).hasRole("EMPLOYER")

                .requestMatchers(
                    HttpMethod.POST,
                    "/api/applications"
                ).hasRole("WORKER")

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/applications/worker/**"
                ).hasRole("WORKER")

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/applications/employer/**"
                ).hasRole("EMPLOYER")

                .requestMatchers(
                    HttpMethod.PATCH,
                    "/api/applications/*/status"
                ).hasRole("EMPLOYER")

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/matching/**"
                ).hasRole("EMPLOYER")

                .requestMatchers(
                    HttpMethod.POST,
                    "/api/reports"
                ).hasRole("WORKER")

                .anyRequest().denyAll()
            )

            .exceptionHandling(errors -> errors

                    .authenticationEntryPoint(
                            (request, response, exception) ->
                                    response.sendError(401)
                    )

                    .accessDeniedHandler(
                            (request, response, exception) ->
                                    response.sendError(403)
                    )
            )

            .addFilterBefore(
                    new TokenAuthenticationFilter(
                            tokenService,
                            userRepository
                    ),
                    UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration config = new CorsConfiguration();

        config.setAllowedOrigins(
                List.of("http://localhost:3000")
        );

        config.setAllowedMethods(
                List.of(
                        "GET", "POST", "PUT",
                        "PATCH", "DELETE", "OPTIONS"
                )
        );

        config.setAllowedHeaders(
                List.of("Authorization", "Content-Type")
        );

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", config);

        return source;
    }
}