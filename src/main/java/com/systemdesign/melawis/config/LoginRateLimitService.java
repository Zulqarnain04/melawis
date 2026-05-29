package com.systemdesign.melawis.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Sliding-window rate limiter for login attempts.
 *
 * Two independent limiters run side-by-side:
 *   - per client IP    — defends against single-origin brute force
 *   - per account email — defends against distributed attacks that rotate
 *                         X-Forwarded-For while targeting one account
 *
 * Both must allow the request for the login to proceed.
 *
 * Synchronization is done on the deque object itself (the value stored in
 * the map). When an entry is removed by {@link #cleanup()}, a subsequent
 * caller's computeIfAbsent installs a fresh deque, so the race window
 * between "lock acquired" and "value removed" cannot corrupt state.
 *
 * Note: state is in-memory only. Resets on restart.
 * For multi-instance deployments, move state to Redis.
 */
@Component
public class LoginRateLimitService {

    private static final Logger log = LoggerFactory.getLogger(LoginRateLimitService.class);

    private static final int MAX_ATTEMPTS = 5;
    static final long WINDOW_MS = 60_000L;

    private final ConcurrentHashMap<String, Deque<Long>> ipAttempts = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Deque<Long>> accountAttempts = new ConcurrentHashMap<>();

    public boolean isAllowed(String clientIp) {
        return tryRecord(ipAttempts, clientIp);
    }

    public long getRetryAfterSeconds(String clientIp) {
        return computeRetryAfterSeconds(ipAttempts, clientIp);
    }

    public boolean isAllowedForAccount(String email) {
        if (email == null || email.isBlank()) {
            return true;
        }
        return tryRecord(accountAttempts, email.trim().toLowerCase());
    }

    public long getAccountRetryAfterSeconds(String email) {
        if (email == null || email.isBlank()) {
            return 0L;
        }
        return computeRetryAfterSeconds(accountAttempts, email.trim().toLowerCase());
    }

    private boolean tryRecord(ConcurrentHashMap<String, Deque<Long>> store, String key) {
        long now = System.currentTimeMillis();
        Deque<Long> timestamps = store.computeIfAbsent(key, k -> new ArrayDeque<>());

        synchronized (timestamps) {
            pruneExpired(timestamps, now);

            if (timestamps.size() >= MAX_ATTEMPTS) {
                return false;
            }

            timestamps.addLast(now);
            return true;
        }
    }

    private long computeRetryAfterSeconds(ConcurrentHashMap<String, Deque<Long>> store, String key) {
        long now = System.currentTimeMillis();
        Deque<Long> timestamps = store.get(key);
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
        int removed = cleanupStore(ipAttempts, now) + cleanupStore(accountAttempts, now);
        if (removed > 0) {
            log.debug("Rate limiter cleanup: removed {} stale entries.", removed);
        }
    }

    private int cleanupStore(ConcurrentHashMap<String, Deque<Long>> store, long now) {
        int before = store.size();
        store.entrySet().removeIf(entry -> {
            Deque<Long> timestamps = entry.getValue();
            synchronized (timestamps) {
                pruneExpired(timestamps, now);
                return timestamps.isEmpty();
            }
        });
        return before - store.size();
    }
}
