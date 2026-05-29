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
import com.systemdesign.melawis.user.mapper.UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    // Prevents timing-based user enumeration. Computed once at construction so
    // BCrypt always runs a full round when the email is unknown, equalizing
    // response time for "wrong email" vs "wrong password".
    private final String dummyHash;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.dummyHash = passwordEncoder.encode("dummy-password-for-timing-only");
    }

    public LoginResponse login(LoginRequest request) {
        Optional<User> userOpt = userRepository.findByEmail(request.getEmail());

        String hashToCheck = userOpt.map(User::getPasswordHash).orElse(dummyHash);
        boolean passwordMatches = passwordEncoder.matches(request.getPassword(), hashToCheck);

        User user = userOpt.filter(u -> passwordMatches).orElseThrow(() -> {
            // Log failure without exposing the email (PII) or which field was wrong
            log.warn("[SECURITY] Login failed: invalid credentials.");
            return new BadRequestException("Invalid email or password.");
        });

        if (user.getAccountStatus() != AccountStatus.ACTIVE) {
            log.warn("[SECURITY] Login attempt for inactive account. userId={}", user.getId());
            throw new ForbiddenException("This account is inactive. Please contact the administrator.");
        }

        String token = jwtService.generateToken(user);

        log.info("[SECURITY] Login successful. userId={}", user.getId());

        return new LoginResponse(
                token,
                "Bearer",
                jwtService.getJwtExpiration(),
                UserMapper.toResponse(user)
        );
    }

    /**
     * Invalidates all existing tokens for the user by incrementing their
     * tokenVersion in the DB. Any token carrying the old version will
     * fail the version check in JwtAuthenticationFilter on the next request.
     */
    @Transactional
    public void logout(CustomUserDetails currentUser) {
        userRepository.incrementTokenVersion(currentUser.getId());
        log.info("[SECURITY] User logged out, all tokens revoked. userId={}", currentUser.getId());
    }
}