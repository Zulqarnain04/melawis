package com.systemdesign.melawis.auth;

import com.systemdesign.melawis.auth.dto.LoginRequest;
import com.systemdesign.melawis.auth.dto.LoginResponse;
import com.systemdesign.melawis.common.exception.BadRequestException;
import com.systemdesign.melawis.common.exception.ForbiddenException;
import com.systemdesign.melawis.security.JwtService;
import com.systemdesign.melawis.user.AccountStatus;
import com.systemdesign.melawis.user.User;
import com.systemdesign.melawis.user.UserRepository;
import com.systemdesign.melawis.user.mapper.UserMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Handles authentication business logic.
 */
@Service
public class AuthService {

    // Used when the email is not found to prevent timing-based user enumeration.
    // BCrypt always runs so response time is identical whether the email exists or not.
    private static final String DUMMY_HASH =
            "$2a$12$abcdefghijklmnopqrstuvuDummyHashForTimingProtectionOnly";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public LoginResponse login(LoginRequest request) {
        Optional<User> userOpt = userRepository.findByEmail(request.getEmail());

        // Always run BCrypt regardless of whether the email was found.
        // This ensures identical response time for "wrong email" vs "wrong password",
        // preventing user enumeration via timing measurement.
        String hashToCheck = userOpt.map(User::getPasswordHash).orElse(DUMMY_HASH);
        boolean passwordMatches = passwordEncoder.matches(request.getPassword(), hashToCheck);

        User user = userOpt.filter(u -> passwordMatches)
                .orElseThrow(() -> new BadRequestException("Invalid email or password."));

        if (user.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new ForbiddenException("This account is inactive. Please contact the administrator.");
        }

        String token = jwtService.generateToken(user);

        return new LoginResponse(
                token,
                "Bearer",
                jwtService.getJwtExpiration(),
                UserMapper.toResponse(user)
        );
    }
}