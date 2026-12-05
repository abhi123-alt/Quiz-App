package com.quizapp.util;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class RequestRateLimiterTest {

    @Before
    public void reset() {
        RequestRateLimiter.clearAll();
    }

    @Test
    public void limitsRegistrationsPerIp() {
        String ip = "203.0.113.10";
        for (int i = 0; i < 5; i++) {
            assertTrue(RequestRateLimiter.allowRegistration(ip));
        }
        assertFalse(RequestRateLimiter.allowRegistration(ip));
        assertTrue(RequestRateLimiter.allowRegistration("203.0.113.11"));
    }
}
