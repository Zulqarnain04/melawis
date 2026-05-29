package com.systemdesign.melawis.user;

import tools.jackson.databind.ObjectMapper;
import com.systemdesign.melawis.common.exception.ForbiddenException;
import com.systemdesign.melawis.config.SecurityConfig;
import com.systemdesign.melawis.config.WriteRateLimitFilter;
import com.systemdesign.melawis.config.WriteRateLimitService;
import com.systemdesign.melawis.security.CustomUserDetails;
import com.systemdesign.melawis.security.CustomUserDetailsService;
import com.systemdesign.melawis.security.JwtAuthenticationFilter;
import com.systemdesign.melawis.security.JwtService;
import com.systemdesign.melawis.user.dto.CreateUserRequest;
import com.systemdesign.melawis.user.dto.UserResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Security tests for the user management endpoints.
 *
 * Covers:
 * - Unauthenticated access → 4xx
 * - RESIDENT role accessing admin-only endpoint → 403
 * - ADMIN role → 200
 * - Pagination abuse (size=0, size=999, page=-1) → 400
 * - Invalid phone number format → 400
 * - Weak password → 400
 * - passwordHash never exposed in response
 */
@WebMvcTest(UserController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class, WriteRateLimitFilter.class})
class UserControllerSecurityTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @MockitoBean private UserService userService;
    @MockitoBean private JwtService jwtService;
    @MockitoBean private CustomUserDetailsService customUserDetailsService;
    @MockitoBean private WriteRateLimitService writeRateLimitService;

    private static final String ADMIN_TOKEN = "admin-token";
    private static final String RESIDENT_TOKEN = "resident-token";
    private static final String ADMIN_EMAIL = "admin@melawis.com";
    private static final String RESIDENT_EMAIL = "resident@melawis.com";

    private CustomUserDetails adminDetails;
    private CustomUserDetails residentDetails;

    @BeforeEach
    void setUp() {
        User adminUser = new User("Admin", ADMIN_EMAIL, "hash",
                UserRole.ADMIN, "A-01", "0123456789", AccountStatus.ACTIVE);
        adminUser.setId(1L);
        adminDetails = new CustomUserDetails(adminUser);

        User residentUser = new User("Resident", RESIDENT_EMAIL, "hash",
                UserRole.RESIDENT, "B-02", "0123456789", AccountStatus.ACTIVE);
        residentUser.setId(2L);
        residentDetails = new CustomUserDetails(residentUser);

        // JWT mocks for ADMIN token
        given(jwtService.extractEmail(ADMIN_TOKEN)).willReturn(ADMIN_EMAIL);
        given(jwtService.isTokenValid(eq(ADMIN_TOKEN), any())).willReturn(true);
        given(jwtService.extractTokenVersion(ADMIN_TOKEN)).willReturn(0);
        given(customUserDetailsService.loadUserByUsername(ADMIN_EMAIL)).willReturn(adminDetails);

        // JWT mocks for RESIDENT token
        given(jwtService.extractEmail(RESIDENT_TOKEN)).willReturn(RESIDENT_EMAIL);
        given(jwtService.isTokenValid(eq(RESIDENT_TOKEN), any())).willReturn(true);
        given(jwtService.extractTokenVersion(RESIDENT_TOKEN)).willReturn(0);
        given(customUserDetailsService.loadUserByUsername(RESIDENT_EMAIL)).willReturn(residentDetails);

        // Write throttle allows by default
        given(writeRateLimitService.isAllowed(anyString())).willReturn(true);
    }

    // -------------------------------------------------------------------------
    // GET /api/users — access control
    // -------------------------------------------------------------------------

    @Test
    void getAllUsers_withNoToken_returns4xx() throws Exception {
        mockMvc.perform(get("/api/users"))
                .andExpect(status().is4xxClientError());
    }

    @Test
    void getAllUsers_withResidentToken_returns403() throws Exception {
        // Service enforces role — throws ForbiddenException for non-admins
        given(userService.getAllUsers(any(), anyInt(), anyInt()))
                .willThrow(new ForbiddenException("Only admin users can perform this action."));

        mockMvc.perform(get("/api/users")
                        .header("Authorization", "Bearer " + RESIDENT_TOKEN))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Only admin users can perform this action."));
    }

    @Test
    void getAllUsers_withAdminToken_returns200() throws Exception {
        UserResponse userResponse = new UserResponse(
                1L, "Admin", ADMIN_EMAIL, UserRole.ADMIN,
                "A-01", "0123456789", AccountStatus.ACTIVE,
                LocalDateTime.now(), LocalDateTime.now()
        );
        given(userService.getAllUsers(any(), anyInt(), anyInt()))
                .willReturn(new PageImpl<>(List.of(userResponse), PageRequest.of(0, 20), 1));

        mockMvc.perform(get("/api/users")
                        .header("Authorization", "Bearer " + ADMIN_TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                // passwordHash must never appear in any response
                .andExpect(jsonPath("$.data.content[0].passwordHash").doesNotExist());
    }

    // -------------------------------------------------------------------------
    // GET /api/users — pagination abuse prevention
    // -------------------------------------------------------------------------

    @Test
    void getAllUsers_withNegativePage_returns400() throws Exception {
        mockMvc.perform(get("/api/users")
                        .param("page", "-1")
                        .header("Authorization", "Bearer " + ADMIN_TOKEN))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.page").exists());
    }

    @Test
    void getAllUsers_withZeroSize_returns400() throws Exception {
        mockMvc.perform(get("/api/users")
                        .param("size", "0")
                        .header("Authorization", "Bearer " + ADMIN_TOKEN))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.size").exists());
    }

    @Test
    void getAllUsers_withOversizedPage_returns400() throws Exception {
        mockMvc.perform(get("/api/users")
                        .param("size", "999999")
                        .header("Authorization", "Bearer " + ADMIN_TOKEN))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.size").exists());
    }

    @Test
    void getAllUsers_withMaxAllowedSize_returns200() throws Exception {
        given(userService.getAllUsers(any(), anyInt(), anyInt()))
                .willReturn(new PageImpl<>(List.of(), PageRequest.of(0, 100), 0));

        mockMvc.perform(get("/api/users")
                        .param("size", "100")
                        .header("Authorization", "Bearer " + ADMIN_TOKEN))
                .andExpect(status().isOk());
    }

    // -------------------------------------------------------------------------
    // POST /api/users — input validation
    // -------------------------------------------------------------------------

    @Test
    void createUser_withNoToken_returns4xx() throws Exception {
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().is4xxClientError());
    }

    @Test
    void createUser_withWeakPassword_returns400() throws Exception {
        CreateUserRequest request = new CreateUserRequest();
        request.setName("Test User");
        request.setEmail("test@melawis.com");
        request.setPassword("weakpassword"); // no uppercase, no digit
        request.setRole(UserRole.RESIDENT);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .header("Authorization", "Bearer " + ADMIN_TOKEN))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.password").exists());
    }

    @Test
    void createUser_withInvalidPhoneNumber_returns400() throws Exception {
        CreateUserRequest request = new CreateUserRequest();
        request.setName("Test User");
        request.setEmail("test@melawis.com");
        request.setPassword("SecurePass1");
        request.setRole(UserRole.RESIDENT);
        request.setPhoneNo("abc!!!"); // invalid format

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .header("Authorization", "Bearer " + ADMIN_TOKEN))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.phoneNo").exists());
    }

    @Test
    void createUser_withValidPhoneNumber_passesValidation() throws Exception {
        CreateUserRequest request = new CreateUserRequest();
        request.setName("Test User");
        request.setEmail("test@melawis.com");
        request.setPassword("SecurePass1");
        request.setRole(UserRole.RESIDENT);
        request.setPhoneNo("+60123456789"); // valid Malaysian phone

        UserResponse userResponse = new UserResponse(
                3L, "Test User", "test@melawis.com", UserRole.RESIDENT,
                null, "+60123456789", AccountStatus.ACTIVE,
                LocalDateTime.now(), LocalDateTime.now()
        );
        given(userService.createUser(any(), any())).willReturn(userResponse);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .header("Authorization", "Bearer " + ADMIN_TOKEN))
                .andExpect(status().isCreated());
    }

    @Test
    void createUser_withEmptyPhoneNumber_passesValidation() throws Exception {
        // Empty string is allowed — frontend can send "" to mean "no phone"
        CreateUserRequest request = new CreateUserRequest();
        request.setName("Test User");
        request.setEmail("test@melawis.com");
        request.setPassword("SecurePass1");
        request.setRole(UserRole.RESIDENT);
        request.setPhoneNo(""); // empty is allowed

        UserResponse userResponse = new UserResponse(
                3L, "Test User", "test@melawis.com", UserRole.RESIDENT,
                null, null, AccountStatus.ACTIVE,
                LocalDateTime.now(), LocalDateTime.now()
        );
        given(userService.createUser(any(), any())).willReturn(userResponse);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .header("Authorization", "Bearer " + ADMIN_TOKEN))
                .andExpect(status().isCreated());
    }

    @Test
    void createUser_withMissingRequiredFields_returns400WithAllErrors() throws Exception {
        // Empty body — all required fields missing
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}")
                        .header("Authorization", "Bearer " + ADMIN_TOKEN))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.name").exists())
                .andExpect(jsonPath("$.validationErrors.email").exists())
                .andExpect(jsonPath("$.validationErrors.password").exists())
                .andExpect(jsonPath("$.validationErrors.role").exists());
    }

    // -------------------------------------------------------------------------
    // Cross-user access — residents cannot access other users' data
    // -------------------------------------------------------------------------

    @Test
    void getUserById_withResidentToken_returns403() throws Exception {
        given(userService.getUserById(anyLong(), any()))
                .willThrow(new ForbiddenException("Only admin users can perform this action."));

        mockMvc.perform(get("/api/users/99")
                        .header("Authorization", "Bearer " + RESIDENT_TOKEN))
                .andExpect(status().isForbidden());
    }
}