package com.quizapp.util;

import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory sliding-window rate limiter to mitigate brute-force login attempts.
 */
public final class LoginRateLimiter {

    private static final int MAX_ATTEMPTS = 5;
    private static final long WINDOW_MS = 5 * 60_000L;
    private static final long LOCKOUT_MS = 60_000L;
    private static final int PRUNE_THRESHOLD = 2000;
    private static final ConcurrentHashMap<String, AttemptRecord> ATTEMPTS = new ConcurrentHashMap<>();

    private LoginRateLimiter() {
    }

    private static final class AttemptRecord {
        int failedCount;
        long windowStartMs;
        long lockedUntilMs;
    }

    private static String normalizeKey(String ip, String email) {
        String safeIp = ip != null ? ip.trim() : "unknown";
        String safeEmail = email != null ? email.trim().toLowerCase() : "";
        return safeIp + "|" + safeEmail;
    }

    public static boolean isBlocked(String ip, String email) {
        String key = normalizeKey(ip, email);
        AttemptRecord record = ATTEMPTS.get(key);
        if (record == null) {
            return false;
        }
        long now = System.currentTimeMillis();
        synchronized (record) {
            if (record.lockedUntilMs > now) {
                return true;
            }
            if (now - record.windowStartMs > WINDOW_MS) {
                ATTEMPTS.remove(key, record);
                return false;
            }
            return false;
        }
    }

    public static void recordFailure(String ip, String email) {
        String key = normalizeKey(ip, email);
        long now = System.currentTimeMillis();
        if (ATTEMPTS.size() > PRUNE_THRESHOLD) {
            ATTEMPTS.entrySet().removeIf(e -> now - e.getValue().windowStartMs > WINDOW_MS && e.getValue().lockedUntilMs <= now);
        }
        AttemptRecord record = ATTEMPTS.computeIfAbsent(key, k -> {
            AttemptRecord r = new AttemptRecord();
            r.windowStartMs = now;
            return r;
        });
        synchronized (record) {
            if (now - record.windowStartMs > WINDOW_MS) {
                record.failedCount = 0;
                record.windowStartMs = now;
                record.lockedUntilMs = 0;
            }
            record.failedCount++;
            if (record.failedCount >= MAX_ATTEMPTS) {
                record.lockedUntilMs = now + LOCKOUT_MS;
            }
        }
    }

    public static void recordSuccess(String ip, String email) {
        ATTEMPTS.remove(normalizeKey(ip, email));
    }

    public static void clearAll() {
        ATTEMPTS.clear();
    }
}
