package com.systemdesign.melawis.security;

import com.systemdesign.melawis.user.AccountStatus;
import com.systemdesign.melawis.user.User;
import com.systemdesign.melawis.user.UserRole;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Pure unit tests for {@link JwtService}.
 *
 * Covers:
 * - secret-length precondition;
 * - generated tokens round-trip (subject, tokenVersion);
 * - tokens minted by a different issuer / audience are rejected.
 */
class JwtServiceTest {

    private static final String SECRET_32_BYTES = "0123456789abcdef0123456789abcdef"; // exactly 32
    private static final long ONE_HOUR_MS = 3_600_000L;

    private JwtService service;

    @BeforeEach
    void setUp() {
        service = new JwtService(SECRET_32_BYTES, ONE_HOUR_MS, "melawis", "melawis-web");
    }

    @Test
    void constructor_rejectsShortSecret() {
        assertThatThrownBy(() -> new JwtService("too-short", ONE_HOUR_MS, "iss", "aud"))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void generatedToken_carriesSubjectAndTokenVersion() {
        User user = sampleUser(7);

        String token = service.generateToken(user);

        assertThat(service.extractEmail(token)).isEqualTo(user.getEmail());
        assertThat(service.extractTokenVersion(token)).isEqualTo(7);
    }

    @Test
    void tokenMintedByWrongIssuer_isRejected() {
        JwtService other = new JwtService(SECRET_32_BYTES, ONE_HOUR_MS, "someone-else", "melawis-web");
        String foreign = other.generateToken(sampleUser(0));

        assertThatThrownBy(() -> service.extractEmail(foreign))
                .isInstanceOf(JwtException.class);
    }

    @Test
    void tokenMintedByWrongAudience_isRejected() {
        JwtService other = new JwtService(SECRET_32_BYTES, ONE_HOUR_MS, "melawis", "another-app");
        String foreign = other.generateToken(sampleUser(0));

        assertThatThrownBy(() -> service.extractEmail(foreign))
                .isInstanceOf(JwtException.class);
    }

    @Test
    void tamperedSignature_isRejected() {
        JwtService other = new JwtService("zzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzz", ONE_HOUR_MS, "melawis", "melawis-web");
        String foreign = other.generateToken(sampleUser(0));

        assertThatThrownBy(() -> service.extractEmail(foreign))
                .isInstanceOf(JwtException.class);
    }

    private User sampleUser(int tokenVersion) {
        User u = new User("Test User", "test@example.com", "hash",
                UserRole.ADMIN, null, null, AccountStatus.ACTIVE);
        u.setId(1L);
        u.setTokenVersion(tokenVersion);
        return u;
    }
}
