package com.systemdesign.melawis.config;

import com.systemdesign.melawis.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Security configuration for the backend REST API.
 *
 * Public endpoints:
 * - GET /api/test
 * - POST /api/auth/login
 *
 * Protected endpoints:
 * - Everything else
 *
 * This config uses JWT through JwtAuthenticationFilter.
 */
@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Enable CORS using CorsConfig.java.
                .cors(cors -> {
                })

                // CSRF is disabled because this backend is a stateless REST API.
                .csrf(AbstractHttpConfigurer::disable)

                // No server-side session because JWT is used.
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/test", "/api/auth/login").permitAll()
                        .anyRequest().authenticated()
                )

                // Add JWT filter before Spring Security's username/password filter.
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)

                // Disable default login page because React handles login.
                .formLogin(AbstractHttpConfigurer::disable)

                // Disable browser basic-auth popup.
                .httpBasic(AbstractHttpConfigurer::disable);

        return http.build();
    }
}