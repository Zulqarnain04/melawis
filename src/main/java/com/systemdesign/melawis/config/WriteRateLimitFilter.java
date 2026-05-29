package com.systemdesign.melawis.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Set;

/**
 * Throttles state-changing HTTP methods so a single client cannot overload
 * the API. Login is excluded because {@link LoginRateLimitService} already
 * applies a stricter, account-aware limit there. Logout is excluded because
 * it is part of the auth flow and should never be the thing rate-limited
 * away from a user trying to sign out.
 *
 * Runs after {@link com.systemdesign.melawis.security.JwtAuthenticationFilter}
 * so a future improvement can switch the key from IP to authenticated user ID.
 */
@Component
public class WriteRateLimitFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(WriteRateLimitFilter.class);

    private static final Set<String> WRITE_METHODS = Set.of("POST", "PUT", "PATCH", "DELETE");
    private static final Set<String> EXCLUDED_PATHS = Set.of("/api/auth/login", "/api/auth/logout");

    private final WriteRateLimitService writeRateLimitService;

    public WriteRateLimitFilter(WriteRateLimitService writeRateLimitService) {
        this.writeRateLimitService = writeRateLimitService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        if (!WRITE_METHODS.contains(request.getMethod())
                || EXCLUDED_PATHS.contains(request.getRequestURI())) {
            filterChain.doFilter(request, response);
            return;
        }

        String clientIp = request.getRemoteAddr();

        if (writeRateLimitService.isAllowed(clientIp)) {
            filterChain.doFilter(request, response);
            return;
        }

        long retryAfter = writeRateLimitService.getRetryAfterSeconds(clientIp);
        log.warn("[SECURITY] Write rate limit exceeded. ip={} uri={}",
                clientIp, request.getRequestURI());

        response.setStatus(429);
        response.setHeader("Retry-After", String.valueOf(retryAfter));
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(buildErrorBody(request.getRequestURI()));
    }

    /**
     * Hand-rolled JSON so this filter does not need a Jackson dependency.
     * Shape matches {@link com.systemdesign.melawis.common.response.ErrorResponse}.
     */
    private String buildErrorBody(String path) {
        String escapedPath = path == null ? "" : path.replace("\\", "\\\\").replace("\"", "\\\"");
        return "{"
                + "\"success\":false,"
                + "\"status\":429,"
                + "\"error\":\"Too Many Requests\","
                + "\"message\":\"Too many requests. Please slow down and try again shortly.\","
                + "\"path\":\"" + escapedPath + "\","
                + "\"timestamp\":\"" + LocalDateTime.now() + "\""
                + "}";
    }
}
