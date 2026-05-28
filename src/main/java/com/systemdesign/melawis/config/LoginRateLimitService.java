package com.systemdesign.melawis.config;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Sliding-window rate limiter for login attempts, keyed by client IP.
 * Allows MAX_ATTEMPTS per WINDOW_MS before returning false.
 */
@Component
public class LoginRateLimitService {

    private static final int MAX_ATTEMPTS = 5;
    private static final long WINDOW_MS = 60_000L;

    private final ConcurrentHashMap<String, Object> locks = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Deque<Long>> attempts = new ConcurrentHashMap<>();

    public boolean isAllowed(String clientIp) {
        long now = System.currentTimeMillis();
        Object lock = locks.computeIfAbsent(clientIp, k -> new Object());

        synchronized (lock) {
            Deque<Long> timestamps = attempts.computeIfAbsent(clientIp, k -> new ArrayDeque<>());

            while (!timestamps.isEmpty() && now - timestamps.peekFirst() > WINDOW_MS) {
                timestamps.pollFirst();
            }

            if (timestamps.size() >= MAX_ATTEMPTS) {
                return false;
            }

            timestamps.addLast(now);
            return true;
        }
    }

    @Scheduled(fixedDelay = 300_000)
    public void cleanup() {
        long now = System.currentTimeMillis();
        attempts.entrySet().removeIf(entry -> {
            String ip = entry.getKey();
            Object lock = locks.computeIfAbsent(ip, k -> new Object());
            synchronized (lock) {
                entry.getValue().removeIf(t -> now - t > WINDOW_MS);
                if (entry.getValue().isEmpty()) {
                    locks.remove(ip);
                    return true;
                }
                return false;
            }
        });
    }
}
