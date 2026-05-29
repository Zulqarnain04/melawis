package com.systemdesign.melawis.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Sliding-window rate limiter for write requests (POST/PUT/PATCH/DELETE),
 * keyed by client IP. Higher cap than {@link LoginRateLimitService} because
 * write traffic is expected from authenticated users.
 *
 * Same synchronization pattern as the login limiter: locks live on the deque
 * stored in the map, so cleanup cannot race with concurrent recorders.
 */
@Component
public class WriteRateLimitService {

    private static final Logger log = LoggerFactory.getLogger(WriteRateLimitService.class);

    private static final int MAX_WRITES_PER_MINUTE = 60;
    private static final long WINDOW_MS = 60_000L;

    private final ConcurrentHashMap<String, Deque<Long>> attempts = new ConcurrentHashMap<>();

    public boolean isAllowed(String clientIp) {
        long now = System.currentTimeMillis();
        Deque<Long> timestamps = attempts.computeIfAbsent(clientIp, k -> new ArrayDeque<>());

        synchronized (timestamps) {
            pruneExpired(timestamps, now);

            if (timestamps.size() >= MAX_WRITES_PER_MINUTE) {
                return false;
            }

            timestamps.addLast(now);
            return true;
        }
    }

    public long getRetryAfterSeconds(String clientIp) {
        long now = System.currentTimeMillis();
        Deque<Long> timestamps = attempts.get(clientIp);
        if (timestamps == null) {
            return 0L;
        }

        synchronized (timestamps) {
            pruneExpired(timestamps, now);
            if (timestamps.isEmpty()) {
                return 0L;
            }
            long windowExpiresAt = timestamps.peekFirst() + WINDOW_MS;
            long remainingMs = windowExpiresAt - now;
            return remainingMs > 0 ? (remainingMs / 1000) + 1 : 0L;
        }
    }

    private void pruneExpired(Deque<Long> timestamps, long now) {
        while (!timestamps.isEmpty() && now - timestamps.peekFirst() > WINDOW_MS) {
            timestamps.pollFirst();
        }
    }

    @Scheduled(fixedDelay = 300_000)
    public void cleanup() {
        long now = System.currentTimeMillis();
        int before = attempts.size();
        attempts.entrySet().removeIf(entry -> {
            Deque<Long> timestamps = entry.getValue();
            synchronized (timestamps) {
                pruneExpired(timestamps, now);
                return timestamps.isEmpty();
            }
        });
        int removed = before - attempts.size();
        if (removed > 0) {
            log.debug("Write rate limiter cleanup: removed {} stale IP entries.", removed);
        }
    }
}
