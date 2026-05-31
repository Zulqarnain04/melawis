package com.systemdesign.melawis.config;

import com.systemdesign.melawis.security.JwtAuthenticationFilter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;
import org.springframework.security.web.header.writers.StaticHeadersWriter;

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
 *
 * Security headers applied on every response:
 * - Content-Security-Policy  : locks down resource loading; denies framing
 * - X-Frame-Options          : denies framing (redundant with CSP, belt-and-suspenders)
 * - X-Content-Type-Options   : prevents MIME-type sniffing
 * - Referrer-Policy          : no referrer information sent on any request
 * - Strict-Transport-Security: enforces HTTPS for 1 year including subdomains
 * - Permissions-Policy       : disables sensitive browser features this API never uses
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final WriteRateLimitFilter writeRateLimitFilter;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter,
            WriteRateLimitFilter writeRateLimitFilter
    ) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.writeRateLimitFilter = writeRateLimitFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Enable CORS using CorsConfig.java.
                .cors(cors -> {
                })

                // CSRF stays disabled only because auth uses Authorization: Bearer.
                // If JWT ever moves to a cookie, re-enable CSRF and revisit
                // CorsConfig.allowCredentials at the same time.
                .csrf(AbstractHttpConfigurer::disable)

                // No server-side session because JWT is used.
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/api/auth/login", "/api/test").permitAll()
                        .anyRequest().authenticated()
                )

                // Add JWT filter before Spring Security's username/password filter.
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)

                // Throttle write traffic after authentication so the limiter
                // can be upgraded to per-user keying later.
                .addFilterAfter(writeRateLimitFilter, JwtAuthenticationFilter.class)

                // Disable default login page because React handles login.
                .formLogin(AbstractHttpConfigurer::disable)

                // Disable browser basic-auth popup.
                .httpBasic(AbstractHttpConfigurer::disable)

                // Security response headers.
                .headers(headers -> headers

                        // CSP: this is a pure REST API — it serves no HTML, images, or scripts.
                        // default-src 'none' blocks everything.
                        // frame-ancestors 'none' prevents this API from being embedded in a frame.
                        .contentSecurityPolicy(csp -> csp
                                .policyDirectives(
                                        "default-src 'none'; " +
                                                "frame-ancestors 'none'"
                                )
                        )

                        // Belt-and-suspenders: also set X-Frame-Options: DENY in case
                        // an older browser or proxy ignores CSP frame-ancestors.
                        .frameOptions(frame -> frame.deny())

                        // Prevents browsers from MIME-sniffing a response away from the
                        // declared Content-Type. Stops content-type confusion attacks.
                        .contentTypeOptions(contentTypeOptions -> {
                        })

                        // Send no referrer information on any request originating
                        // from this API's responses.
                        .referrerPolicy(referrer -> referrer
                                .policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.NO_REFERRER)
                        )

                        // Enforce HTTPS for 1 year, including subdomains.
                        // Only meaningful when the app is behind HTTPS (production).
                        // Safe to include in dev — non-HTTPS browsers simply ignore it.
                        .httpStrictTransportSecurity(hsts -> hsts
                                .includeSubDomains(true)
                                .maxAgeInSeconds(31_536_000)
                        )

                        // Disable browser features this API has no reason to use.
                        // Prevents a compromised response from accessing camera,
                        // microphone, location, or payment APIs on the client.
                        .addHeaderWriter(new StaticHeadersWriter(
                                "Permissions-Policy",
                                "camera=(), microphone=(), geolocation=(), payment=()"
                        ))
                );

        return http.build();
    }

    /**
     * Spring Boot otherwise auto-registers any @Component filter at the servlet
     * level, so {@link JwtAuthenticationFilter} would run twice — once outside
     * Spring Security's chain (where Spring Security then discards the
     * SecurityContext it set), and again inside the chain. Disabling the
     * servlet-level registration keeps it on the Spring Security chain only.
     */
    @Bean
    public FilterRegistrationBean<JwtAuthenticationFilter> jwtAuthenticationFilterRegistration(
            JwtAuthenticationFilter filter) {
        FilterRegistrationBean<JwtAuthenticationFilter> reg = new FilterRegistrationBean<>(filter);
        reg.setEnabled(false);
        return reg;
    }

    /** Same rationale as {@link #jwtAuthenticationFilterRegistration}. */
    @Bean
    public FilterRegistrationBean<WriteRateLimitFilter> writeRateLimitFilterRegistration(
            WriteRateLimitFilter filter) {
        FilterRegistrationBean<WriteRateLimitFilter> reg = new FilterRegistrationBean<>(filter);
        reg.setEnabled(false);
        return reg;
    }
}