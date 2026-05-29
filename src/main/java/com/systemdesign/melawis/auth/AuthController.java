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
        String clientIp = httpRequest.getRemoteAddr();
        String email = request.getEmail();

        boolean ipAllowed = loginRateLimitService.isAllowed(clientIp);
        boolean accountAllowed = loginRateLimitService.isAllowedForAccount(email);

        if (!ipAllowed || !accountAllowed) {
            long retryAfter = Math.max(
                    loginRateLimitService.getRetryAfterSeconds(clientIp),
                    loginRateLimitService.getAccountRetryAfterSeconds(email)
            );
            log.warn("[SECURITY] Rate limit exceeded. ip={} ipAllowed={} accountAllowed={}",
                    clientIp, ipAllowed, accountAllowed);
            throw new TooManyRequestsException(
                    "Too many login attempts. Please wait before trying again.",
                    retryAfter
            );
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

    @PostMapping("/api/auth/logout")
    public ResponseEntity<ApiResponse<Void>> logout(Authentication authentication) {
        CustomUserDetails currentUser = (CustomUserDetails) authentication.getPrincipal();
        authService.logout(currentUser);

        return ResponseEntity.ok(
                ApiResponse.success("Logged out successfully.")
        );
    }
}