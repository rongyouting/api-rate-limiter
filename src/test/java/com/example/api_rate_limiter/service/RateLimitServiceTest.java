package com.example.api_rate_limiter.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class RateLimitServiceTest {
    private final String HOST_IP = "192.168.100.72";
    // private static final long NANO_TO_SEC = 1_000_000_000L;
    // private static final int WINDOW_DURATION = 60;
    // private static final long WINDOW_DURATION_NANOS = WINDOW_DURATION * NANO_TO_SEC;

    // private static long windowStartTime;

    private RateLimitService rateLimitService;

    // Ensure all test starts with fresh RateLimitService instance
    @BeforeEach
    void setUp() {
        rateLimitService = new RateLimitService();
    }

    // First request from a new IP, should be true
    @Test
    void testFirstRequestNewIP() {
        // windowStartTime = System.nanoTime();
        assertTrue(rateLimitService.isRequestAllowed(HOST_IP));
    }

    // First five request from same IP, should be true
    @Test
    void testFirstFiveRequestSameIp() {
        for (int i = 0; i < 5; i++) {
            assertTrue(rateLimitService.isRequestAllowed(HOST_IP));
        }
    }

    // Sixth request from same IP, should be false
    @Test
    void testSixthRequestSameIP() {
        for (int i = 0; i < 5; i++) {
            assertTrue(rateLimitService.isRequestAllowed(HOST_IP));
        }


        assertFalse(rateLimitService.isRequestAllowed(HOST_IP));
    }

    // First Request from a different IP, should be true
    @Test
    void testFirstRequestDiffIP() {
        boolean isAllowed = rateLimitService.isRequestAllowed("192.168.100.73");

        assertTrue(isAllowed);
    }

    // @Test
    // void requestWindowExpired() {
    //     long elapsedTime;

    //     do {
    //         long currentTime = System.nanoTime();
    //         elapsedTime = currentTime - windowStartTime;
    //     } while (elapsedTime <= WINDOW_DURATION_NANOS);

    //     boolean isAllowed = rateLimitService.isRequestAllowed(HOST_IP);

    //     assertTrue(isAllowed);
    // }
}

