package com.quizapp.util;

import jakarta.servlet.http.HttpServletRequest;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Per-IP rate limiter and client IP helper tuned to handle classroom/campus NAT traffic
 * (hundreds of concurrent students) while still blocking automated bot floods and spam.
 */
public final class RequestRateLimiter {

    private static final int GENERAL_MAX_PER_MIN = 1500;
    private static final long GENERAL_WINDOW_MS = 60_000L;

    private static final int REGISTER_MAX_PER_10_MIN = 120;
    private static final long REGISTER_WINDOW_MS = 10 * 60_000L;

    private static final int PRUNE_THRESHOLD = 2000;
    private static final ConcurrentHashMap<String, WindowCounter> COUNTERS = new ConcurrentHashMap<>();

    private RequestRateLimiter() {
    }

    private static final class WindowCounter {
        int count;
        long windowStartMs;
        long windowMs;
    }

    public static String extractClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            String first = forwarded.split(",")[0].trim();
            if (!first.isEmpty() && first.length() <= 64) {
                return first;
            }
        }
        String realIp = request.getHeader("X-Real-IP");
        if (realIp != null && !realIp.isBlank() && realIp.length() <= 64) {
            return realIp.trim();
        }
        return request.getRemoteAddr();
    }

    public static boolean allowGeneralRequest(String ip) {
        return allow("gen|" + safeIp(ip), GENERAL_MAX_PER_MIN, GENERAL_WINDOW_MS);
    }

    public static boolean allowRegistration(String ip) {
        return allow("reg|" + safeIp(ip), REGISTER_MAX_PER_10_MIN, REGISTER_WINDOW_MS);
    }

    private static boolean allow(String key, int maxRequests, long windowMs) {
        long now = System.currentTimeMillis();
        if (COUNTERS.size() > PRUNE_THRESHOLD) {
            COUNTERS.entrySet().removeIf(e -> now - e.getValue().windowStartMs > e.getValue().windowMs);
        }
        WindowCounter counter = COUNTERS.computeIfAbsent(key, k -> {
            WindowCounter c = new WindowCounter();
            c.windowStartMs = now;
            c.windowMs = windowMs;
            return c;
        });
        synchronized (counter) {
            if (now - counter.windowStartMs > windowMs) {
                counter.count = 0;
                counter.windowStartMs = now;
            }
            counter.count++;
            return counter.count <= maxRequests;
        }
    }

    private static String safeIp(String ip) {
        return (ip == null || ip.isBlank()) ? "unknown" : ip.trim();
    }

    public static void clearAll() {
        COUNTERS.clear();
    }
}
