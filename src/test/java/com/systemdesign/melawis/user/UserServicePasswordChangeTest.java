package com.systemdesign.melawis.user;

import com.systemdesign.melawis.common.exception.BadRequestException;
import com.systemdesign.melawis.security.CustomUserDetails;
import com.systemdesign.melawis.user.dto.ChangePasswordRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class UserServicePasswordChangeTest {

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private UserService service;

    private User existingUser;
    private CustomUserDetails currentUser;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        service = new UserService(userRepository, passwordEncoder);

        existingUser = new User("Test", "user@example.com", "current-hash",
                UserRole.RESIDENT, "A-01", null, AccountStatus.ACTIVE);
        existingUser.setId(42L);
        currentUser = new CustomUserDetails(existingUser);

        given(userRepository.findById(42L)).willReturn(Optional.of(existingUser));
    }

    @Test
    void changePassword_rejectsWrongCurrentPassword() {
        given(passwordEncoder.matches(eq("wrong"), eq("current-hash"))).willReturn(false);

        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setCurrentPassword("wrong");
        request.setNewPassword("BrandNewPw1");

        assertThatThrownBy(() -> service.changePassword(currentUser, request))
                .isInstanceOf(BadRequestException.class);

        verify(userRepository, never()).incrementTokenVersion(anyLong());
    }

    @Test
    void changePassword_rejectsReusedPassword() {
        given(passwordEncoder.matches(eq("Same1Same"), eq("current-hash"))).willReturn(true);

        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setCurrentPassword("Same1Same");
        request.setNewPassword("Same1Same");

        assertThatThrownBy(() -> service.changePassword(currentUser, request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("different");
    }

    @Test
    void changePassword_updatesHashAndIncrementsTokenVersion() {
        given(passwordEncoder.matches(eq("OldPw1"), eq("current-hash"))).willReturn(true);
        given(passwordEncoder.matches(eq("BrandNewPw1"), eq("current-hash"))).willReturn(false);
        given(passwordEncoder.encode("BrandNewPw1")).willReturn("new-hash");

        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setCurrentPassword("OldPw1");
        request.setNewPassword("BrandNewPw1");

        service.changePassword(currentUser, request);

        assertThat(existingUser.getPasswordHash()).isEqualTo("new-hash");
        verify(userRepository).save(existingUser);
        verify(userRepository).incrementTokenVersion(42L);
    }
}
