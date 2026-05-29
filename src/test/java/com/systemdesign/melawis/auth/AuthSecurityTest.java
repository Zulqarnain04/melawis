package com.systemdesign.melawis.auth;

import tools.jackson.databind.ObjectMapper;
import com.systemdesign.melawis.auth.dto.LoginRequest;
import com.systemdesign.melawis.auth.dto.LoginResponse;
import com.systemdesign.melawis.common.exception.BadRequestException;
import com.systemdesign.melawis.config.LoginRateLimitService;
import com.systemdesign.melawis.config.SecurityConfig;
import com.systemdesign.melawis.config.WriteRateLimitFilter;
import com.systemdesign.melawis.config.WriteRateLimitService;
import com.systemdesign.melawis.security.CustomUserDetails;
import com.systemdesign.melawis.security.CustomUserDetailsService;
import com.systemdesign.melawis.security.JwtAuthenticationFilter;
import com.systemdesign.melawis.security.JwtService;
import com.systemdesign.melawis.user.AccountStatus;
import com.systemdesign.melawis.user.User;
import com.systemdesign.melawis.user.UserRole;
import com.systemdesign.melawis.user.dto.UserResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Security tests for the authentication endpoints.
 *
 * Uses @WebMvcTest so the full Spring Security filter chain is active,
 * including JwtAuthenticationFilter and SecurityConfig.
 * Services are mocked — no database required.
 *
 * Covers:
 * - Input validation on login (missing fields, invalid email)
 * - Wrong credentials → generic 400 (no user enumeration)
 * - Rate limiting → 429 with Retry-After header
 * - Unauthenticated access to protected endpoint → 4xx
 * - Valid token → 200
 * - Invalid/malformed token → 4xx
 */
@WebMvcTest(AuthController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class, WriteRateLimitFilter.class})
class AuthSecurityTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @MockitoBean private AuthService authService;
    @MockitoBean private LoginRateLimitService loginRateLimitService;
    @MockitoBean private JwtService jwtService;
    @MockitoBean private CustomUserDetailsService customUserDetailsService;
    @MockitoBean private WriteRateLimitService writeRateLimitService;

    private static final String VALID_TOKEN = "valid-admin-token";
    private static final String ADMIN_EMAIL = "admin@melawis.com";

    private CustomUserDetails adminDetails;
    private LoginResponse stubLoginResponse;

    @BeforeEach
    void setUp() {
        User adminUser = new User(
                "Admin User", ADMIN_EMAIL, "hashedPw",
                UserRole.ADMIN, "A-01", "0123456789", AccountStatus.ACTIVE
        );
        adminUser.setId(1L);
        adminDetails = new CustomUserDetails(adminUser);

        UserResponse userResponse = new UserResponse(
                1L, "Admin User", ADMIN_EMAIL, UserRole.ADMIN,
                "A-01", "0123456789", AccountStatus.ACTIVE,
                LocalDateTime.now(), LocalDateTime.now()
        );
        stubLoginResponse = new LoginResponse("generated-jwt", "Bearer", 86400000L, userResponse);

        // Default: rate limiter allows all requests
        given(loginRateLimitService.isAllowed(anyString())).willReturn(true);
        given(loginRateLimitService.isAllowedForAccount(anyString())).willReturn(true);
        given(loginRateLimitService.getRetryAfterSeconds(anyString())).willReturn(60L);
        given(loginRateLimitService.getAccountRetryAfterSeconds(anyString())).willReturn(60L);
        given(writeRateLimitService.isAllowed(anyString())).willReturn(true);

        // JWT mocks for authenticated requests with VALID_TOKEN
        given(jwtService.extractEmail(VALID_TOKEN)).willReturn(ADMIN_EMAIL);
        given(jwtService.isTokenValid(eq(VALID_TOKEN), any())).willReturn(true);
        given(jwtService.extractTokenVersion(VALID_TOKEN)).willReturn(0);
        given(customUserDetailsService.loadUserByUsername(ADMIN_EMAIL)).willReturn(adminDetails);
    }

    // -------------------------------------------------------------------------
    // POST /api/auth/login — input validation
    // -------------------------------------------------------------------------

    @Test
    void login_withNoBody_returns400() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    void login_withMissingEmail_returns400WithFieldError() throws Exception {
        String body = "{\"password\":\"Password1\"}";

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.email").exists());
    }

    @Test
    void login_withMissingPassword_returns400WithFieldError() throws Exception {
        String body = "{\"email\":\"user@test.com\"}";

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.password").exists());
    }

    // -------------------------------------------------------------------------
    // POST /api/auth/login — wrong credentials (no user enumeration)
    // -------------------------------------------------------------------------

    @Test
    void login_withWrongCredentials_returns400WithGenericMessage() throws Exception {
        given(authService.login(any())).willThrow(new BadRequestException("Invalid email or password."));

        LoginRequest request = new LoginRequest("user@test.com", "WrongPass1");
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                // Must be the same message for wrong email AND wrong password
                // to prevent user enumeration
                .andExpect(jsonPath("$.message").value("Invalid email or password."));
    }

    // -------------------------------------------------------------------------
    // POST /api/auth/login — rate limiting
    // -------------------------------------------------------------------------

    @Test
    void login_whenRateLimitExceeded_returns429() throws Exception {
        given(loginRateLimitService.isAllowed(anyString())).willReturn(false);

        LoginRequest request = new LoginRequest("user@test.com", "Password1");
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().is(429));
    }

    @Test
    void login_whenRateLimited_responseIncludesRetryAfterHeader() throws Exception {
        given(loginRateLimitService.isAllowed(anyString())).willReturn(false);
        given(loginRateLimitService.getRetryAfterSeconds(anyString())).willReturn(47L);
        // Make account retry-after smaller so the header reflects the IP-side value.
        given(loginRateLimitService.getAccountRetryAfterSeconds(anyString())).willReturn(0L);

        LoginRequest request = new LoginRequest("user@test.com", "Password1");
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().is(429))
                .andExpect(header().string("Retry-After", "47"));
    }

    @Test
    void login_whenRateLimited_authServiceIsNeverCalled() throws Exception {
        given(loginRateLimitService.isAllowed(anyString())).willReturn(false);

        LoginRequest request = new LoginRequest("user@test.com", "Password1");
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().is(429));

        // authService.login() must never be called when rate limit blocks the request
        org.mockito.Mockito.verify(authService, org.mockito.Mockito.never()).login(any());
    }

    // -------------------------------------------------------------------------
    // POST /api/auth/login — success
    // -------------------------------------------------------------------------

    @Test
    void login_withValidCredentials_returns200WithToken() throws Exception {
        given(authService.login(any())).willReturn(stubLoginResponse);

        LoginRequest request = new LoginRequest(ADMIN_EMAIL, "Password1");
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.token").value("generated-jwt"))
                .andExpect(jsonPath("$.data.tokenType").value("Bearer"));
    }

    // -------------------------------------------------------------------------
    // GET /api/auth/me — access control
    // -------------------------------------------------------------------------

    @Test
    void getMe_withNoToken_returns4xx() throws Exception {
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().is4xxClientError());
    }

    @Test
    void getMe_withMalformedToken_returns4xx() throws Exception {
        // JwtService throws JwtException for bad tokens — filter clears context
        given(jwtService.extractEmail("bad.token.value"))
                .willThrow(new io.jsonwebtoken.JwtException("Invalid token"));

        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer bad.token.value"))
                .andExpect(status().is4xxClientError());
    }

    @Test
    void getMe_withValidToken_returns200WithUserData() throws Exception {
        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + VALID_TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.email").value(ADMIN_EMAIL))
                // passwordHash must never appear in any response
                .andExpect(jsonPath("$.data.passwordHash").doesNotExist());
    }
}