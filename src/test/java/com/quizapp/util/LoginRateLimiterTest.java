package com.quizapp.util;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class LoginRateLimiterTest {

    @Before
    public void resetLimiter() {
        LoginRateLimiter.clearAll();
    }

    @Test
    public void blocksAfterFiveFailuresAndClearsOnSuccess() {
        String ip = "127.0.0.1";
        String email = "tester@example.com";

        for (int i = 0; i < 4; i++) {
            LoginRateLimiter.recordFailure(ip, email);
            assertFalse(LoginRateLimiter.isBlocked(ip, email));
        }

        LoginRateLimiter.recordFailure(ip, email);
        assertTrue(LoginRateLimiter.isBlocked(ip, email));

        LoginRateLimiter.recordSuccess(ip, email);
        assertFalse(LoginRateLimiter.isBlocked(ip, email));
    }
}
