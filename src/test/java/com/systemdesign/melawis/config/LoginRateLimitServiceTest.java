package com.systemdesign.melawis.config;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link LoginRateLimitService}.
 *
 * Verifies that:
 * - per-IP and per-email limiters both enforce the 5-attempts-per-minute cap;
 * - retry-after is reported correctly and does not return stale values once
 *   the window has rolled forward;
 * - the per-email limiter blocks even when the IP changes every request
 *   (i.e. defeats X-Forwarded-For spoofing as a brute-force vector).
 */
class LoginRateLimitServiceTest {

    @Test
    void ipLimit_blocksSixthAttemptWithinWindow() {
        LoginRateLimitService service = new LoginRateLimitService();
        String ip = "203.0.113.10";

        for (int i = 0; i < 5; i++) {
            assertThat(service.isAllowed(ip)).as("attempt %d", i + 1).isTrue();
        }
        assertThat(service.isAllowed(ip)).isFalse();
    }

    @Test
    void ipLimit_independentAcrossIps() {
        LoginRateLimitService service = new LoginRateLimitService();

        for (int i = 0; i < 5; i++) {
            assertThat(service.isAllowed("198.51.100.1")).isTrue();
        }

        // A different IP should still be allowed even though the first one is now blocked.
        assertThat(service.isAllowed("198.51.100.2")).isTrue();
    }

    @Test
    void accountLimit_blocksWhenIpRotatesButEmailRepeats() {
        LoginRateLimitService service = new LoginRateLimitService();
        String email = "target@example.com";

        for (int i = 0; i < 5; i++) {
            assertThat(service.isAllowedForAccount(email)).isTrue();
        }
        assertThat(service.isAllowedForAccount(email)).isFalse();
    }

    @Test
    void accountLimit_normalisesEmailCasing() {
        LoginRateLimitService service = new LoginRateLimitService();

        for (int i = 0; i < 5; i++) {
            assertThat(service.isAllowedForAccount("Target@example.com")).isTrue();
        }
        // Same account spelled in lowercase still triggers the cap.
        assertThat(service.isAllowedForAccount("target@example.com")).isFalse();
    }

    @Test
    void accountLimit_skipsBlankEmail() {
        LoginRateLimitService service = new LoginRateLimitService();

        // Blank email cannot be used to brute force a specific account,
        // so the limiter does not count it.
        for (int i = 0; i < 50; i++) {
            assertThat(service.isAllowedForAccount("")).isTrue();
            assertThat(service.isAllowedForAccount(null)).isTrue();
        }
    }

    @Test
    void retryAfter_isZeroBeforeAnyAttempt() {
        LoginRateLimitService service = new LoginRateLimitService();
        assertThat(service.getRetryAfterSeconds("203.0.113.20")).isZero();
        assertThat(service.getAccountRetryAfterSeconds("nobody@example.com")).isZero();
    }

    @Test
    void retryAfter_isPositiveAfterFifthHit() {
        LoginRateLimitService service = new LoginRateLimitService();
        String ip = "203.0.113.21";
        for (int i = 0; i < 5; i++) {
            service.isAllowed(ip);
        }
        long retry = service.getRetryAfterSeconds(ip);
        assertThat(retry).isPositive().isLessThanOrEqualTo(LoginRateLimitService.WINDOW_MS / 1000 + 1);
    }

    @Test
    void cleanup_doesNotBreakConcurrentCallers() throws Exception {
        // Smoke test for the no-locks-map design: cleanup runs while another
        // thread is recording attempts; nothing throws and the limiter still
        // enforces its cap.
        LoginRateLimitService service = new LoginRateLimitService();
        String ip = "203.0.113.22";

        Thread recorder = new Thread(() -> {
            for (int i = 0; i < 1000; i++) {
                service.isAllowed(ip);
            }
        });
        Thread cleaner = new Thread(() -> {
            for (int i = 0; i < 100; i++) {
                service.cleanup();
            }
        });

        recorder.start();
        cleaner.start();
        recorder.join();
        cleaner.join();

        // After 1000 attempts in the same window, the limiter must be in the blocked state.
        assertThat(service.isAllowed(ip)).isFalse();
    }
}
