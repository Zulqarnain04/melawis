package com.systemdesign.melawis.auth;

import com.systemdesign.melawis.auth.dto.LoginRequest;
import com.systemdesign.melawis.auth.dto.LoginResponse;
import com.systemdesign.melawis.common.exception.BadRequestException;
import com.systemdesign.melawis.common.exception.ForbiddenException;
import com.systemdesign.melawis.security.CustomUserDetails;
import com.systemdesign.melawis.security.JwtService;
import com.systemdesign.melawis.user.AccountStatus;
import com.systemdesign.melawis.user.User;
import com.systemdesign.melawis.user.UserRepository;
import com.systemdesign.melawis.user.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class AuthServiceTest {

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private JwtService jwtService;
    private AuthService service;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        jwtService = mock(JwtService.class);

        // PasswordEncoder.encode is called from the constructor for the dummy hash.
        given(passwordEncoder.encode(anyString())).willReturn("$2a$10$dummyhash");

        service = new AuthService(userRepository, passwordEncoder, jwtService);
    }

    @Test
    void login_runsBcryptEvenWhenEmailIsUnknown() {
        // Defends against timing-based user enumeration. Even with no DB row
        // the encoder must be invoked so an attacker cannot distinguish
        // "wrong email" from "wrong password" by response time.
        given(userRepository.findByEmail("ghost@example.com")).willReturn(Optional.empty());
        given(passwordEncoder.matches(eq("anything"), anyString())).willReturn(false);

        assertThatThrownBy(() -> service.login(new LoginRequest("ghost@example.com", "anything")))
                .isInstanceOf(BadRequestException.class);

        verify(passwordEncoder).matches(eq("anything"), anyString());
    }

    @Test
    void login_throwsForInactiveAccount() {
        User user = activeUser();
        user.setAccountStatus(AccountStatus.INACTIVE);
        given(userRepository.findByEmail(user.getEmail())).willReturn(Optional.of(user));
        given(passwordEncoder.matches(eq("CorrectPw1"), eq(user.getPasswordHash()))).willReturn(true);

        assertThatThrownBy(() -> service.login(new LoginRequest(user.getEmail(), "CorrectPw1")))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void login_returnsTokenForValidCredentials() {
        User user = activeUser();
        given(userRepository.findByEmail(user.getEmail())).willReturn(Optional.of(user));
        given(passwordEncoder.matches(eq("CorrectPw1"), eq(user.getPasswordHash()))).willReturn(true);
        given(jwtService.generateToken(user)).willReturn("signed-jwt");
        given(jwtService.getJwtExpiration()).willReturn(123_456L);

        LoginResponse response = service.login(new LoginRequest(user.getEmail(), "CorrectPw1"));

        assertThat(response.getToken()).isEqualTo("signed-jwt");
        assertThat(response.getExpiresIn()).isEqualTo(123_456L);
    }

    @Test
    void logout_incrementsTokenVersion() {
        User user = activeUser();
        CustomUserDetails details = new CustomUserDetails(user);

        service.logout(details);

        verify(userRepository).incrementTokenVersion(user.getId());
    }

    private User activeUser() {
        User u = new User("Test", "user@example.com", "real-hash",
                UserRole.RESIDENT, "A-01", null, AccountStatus.ACTIVE);
        u.setId(42L);
        return u;
    }
}
