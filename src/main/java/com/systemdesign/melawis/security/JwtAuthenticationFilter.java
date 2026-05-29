package com.systemdesign.melawis.security;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Reads JWT from the Authorization header and validates it on every request.
 *
 * Validation steps (all must pass):
 * 1. Signature is valid.
 * 2. Token is not expired.
 * 3. Email in token matches the loaded user.
 * 4. User account is active (isEnabled).
 * 5. tokenVersion claim matches the current DB value — enables instant revocation on logout.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtService jwtService;
    private final CustomUserDetailsService customUserDetailsService;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            CustomUserDetailsService customUserDetailsService
    ) {
        this.jwtService = jwtService;
        this.customUserDetailsService = customUserDetailsService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authHeader = request.getHeader(AUTHORIZATION_HEADER);

        if (authHeader == null || !authHeader.startsWith(BEARER_PREFIX)) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(BEARER_PREFIX.length());

        try {
            String email = jwtService.extractEmail(token);

            if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails = customUserDetailsService.loadUserByUsername(email);

                // Step 5: tokenVersion check.
                // If the user logged out, their DB version is higher than the token's version.
                // This mismatch immediately invalidates the token without a blacklist.
                int tokenVersion = jwtService.extractTokenVersion(token);
                boolean tokenVersionValid = (userDetails instanceof CustomUserDetails cu)
                        && cu.getTokenVersion() == tokenVersion;

                if (jwtService.isTokenValid(token, userDetails)
                        && userDetails.isEnabled()
                        && tokenVersionValid) {

                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null,
                                    userDetails.getAuthorities()
                            );
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);

                } else if (!tokenVersionValid) {
                    log.warn("[SECURITY] Rejected revoked token (version mismatch). uri={}",
                            request.getRequestURI());
                } else {
                    log.warn("[SECURITY] Token failed validation (expired or email mismatch). uri={}",
                            request.getRequestURI());
                }
            }
        } catch (JwtException | IllegalArgumentException e) {
            log.warn("[SECURITY] Invalid or malformed JWT token. uri={}", request.getRequestURI());
            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }
}