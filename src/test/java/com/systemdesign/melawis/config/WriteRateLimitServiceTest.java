package com.systemdesign.melawis.config;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class WriteRateLimitServiceTest {

    @Test
    void allowsUpToSixtyPerMinute_thenBlocks() {
        WriteRateLimitService service = new WriteRateLimitService();
        String ip = "203.0.113.30";

        for (int i = 0; i < 60; i++) {
            assertThat(service.isAllowed(ip)).as("attempt %d", i + 1).isTrue();
        }
        assertThat(service.isAllowed(ip)).isFalse();
    }

    @Test
    void retryAfter_isPositiveWhenBlocked() {
        WriteRateLimitService service = new WriteRateLimitService();
        String ip = "203.0.113.31";
        for (int i = 0; i < 60; i++) {
            service.isAllowed(ip);
        }
        assertThat(service.getRetryAfterSeconds(ip)).isPositive();
    }

    @Test
    void retryAfter_isZeroForUnseenIp() {
        WriteRateLimitService service = new WriteRateLimitService();
        assertThat(service.getRetryAfterSeconds("203.0.113.32")).isZero();
    }
}
