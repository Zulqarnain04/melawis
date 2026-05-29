package com.systemdesign.melawis.security;

import com.systemdesign.melawis.user.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Objects;

/**
 * Handles JWT token creation, parsing, and validation.
 *
 * Safety:
 * - JWT secret is read from configuration/environment variables.
 * - Password and sensitive personal data are not placed inside token claims.
 * - Tokens carry issuer + audience claims and are rejected if they don't match.
 * - Tokens carry a tokenVersion claim used for instant revocation on logout
 *   or password change (see {@link JwtAuthenticationFilter}).
 */
@Service
public class JwtService {

    private static final Logger log = LoggerFactory.getLogger(JwtService.class);

    private final String jwtSecret;
    private final long jwtExpiration;
    private final String issuer;
    private final String audience;

    public JwtService(
            @Value("${app.jwt.secret}") String jwtSecret,
            @Value("${app.jwt.expiration}") long jwtExpiration,
            @Value("${app.jwt.issuer:melawis}") String issuer,
            @Value("${app.jwt.audience:melawis-web}") String audience
    ) {
        if (jwtSecret == null || jwtSecret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException(
                    "JWT secret must be at least 32 bytes (256 bits). Set the JWT_SECRET environment variable.");
        }
        this.jwtSecret = jwtSecret;
        this.jwtExpiration = jwtExpiration;
        this.issuer = issuer;
        this.audience = audience;
    }

    @PostConstruct
    void logKeyInitialization() {
        log.info("[SECURITY] JWT signing key initialized ({} bytes, issuer={}, audience={}).",
                jwtSecret.getBytes(StandardCharsets.UTF_8).length, issuer, audience);
    }

    public String generateToken(User user) {
        Date issuedAt = new Date();
        Date expirationDate = new Date(System.currentTimeMillis() + jwtExpiration);

        return Jwts.builder()
                .subject(user.getEmail())
                .issuer(issuer)
                .audience().add(audience).and()
                .claim("userId", user.getId())
                .claim("role", user.getRole().name())
                .claim("tokenVersion", user.getTokenVersion())
                .issuedAt(issuedAt)
                .expiration(expirationDate)
                .signWith(getSigningKey())
                .compact();
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        String email = extractEmail(token);

        return Objects.equals(email, userDetails.getUsername()) && !isTokenExpired(token);
    }

    public String extractEmail(String token) {
        return extractAllClaims(token).getSubject();
    }

    public int extractTokenVersion(String token) {
        Object value = extractAllClaims(token).get("tokenVersion");
        if (value == null) {
            return 0;
        }
        return ((Number) value).intValue();
    }

    public Date extractExpiration(String token) {
        return extractAllClaims(token).getExpiration();
    }

    public boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    public long getJwtExpiration() {
        return jwtExpiration;
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .requireIssuer(issuer)
                .requireAudience(audience)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private SecretKey getSigningKey() {
        byte[] keyBytes = jwtSecret.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
