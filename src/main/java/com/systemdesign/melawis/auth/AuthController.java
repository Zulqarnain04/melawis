package com.systemdesign.melawis.auth;

import com.systemdesign.melawis.auth.dto.LoginRequest;
import com.systemdesign.melawis.auth.dto.LoginResponse;
import com.systemdesign.melawis.common.exception.TooManyRequestsException;
import com.systemdesign.melawis.common.response.ApiResponse;
import com.systemdesign.melawis.config.LoginRateLimitService;
import com.systemdesign.melawis.security.CustomUserDetails;
import com.systemdesign.melawis.user.dto.UserResponse;
import com.systemdesign.melawis.user.mapper.UserMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * Authentication API controller.
 *
 * IP resolution:
 * - We use request.getRemoteAddr() exclusively.
 * - X-Forwarded-For is NOT parsed manually here. Instead,
 *   server.forward-headers-strategy=framework in application.yaml delegates
 *   header resolution to Spring, which only processes headers set by a trusted
 *   reverse proxy — not by the client. This prevents IP spoofing that would
 *   allow an attacker to bypass the login rate limiter by rotating fake IPs.
 */
@RestController
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final AuthService authService;
    private final LoginRateLimitService loginRateLimitService;

    public AuthController(AuthService authService, LoginRateLimitService loginRateLimitService) {
        this.authService = authService;
        this.loginRateLimitService = loginRateLimitService;
    }

    @PostMapping("/api/auth/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest
    ) {
        // getRemoteAddr() returns the framework-resolved IP after applying
        // forward-headers-strategy=framework. Client-supplied X-Forwarded-For
        // headers are ignored unless they come from a configured trusted proxy.
        String clientIp = httpRequest.getRemoteAddr();

        if (!loginRateLimitService.isAllowed(clientIp)) {
            log.warn("Rate limit exceeded for IP: {}", clientIp);
            throw new TooManyRequestsException(
                    "Too many login attempts. Please wait a minute before trying again.");
        }

        LoginResponse response = authService.login(request);

        return ResponseEntity.ok(
                ApiResponse.success("Login successful.", response)
        );
    }

    @GetMapping("/api/auth/me")
    public ResponseEntity<ApiResponse<UserResponse>> getCurrentUser(Authentication authentication) {
        CustomUserDetails currentUser = (CustomUserDetails) authentication.getPrincipal();

        UserResponse response = UserMapper.toResponse(currentUser.getUser());

        return ResponseEntity.ok(
                ApiResponse.success("Current user retrieved successfully.", response)
        );
    }
}