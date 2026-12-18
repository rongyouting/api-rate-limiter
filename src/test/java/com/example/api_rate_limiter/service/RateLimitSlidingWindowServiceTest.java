package com.example.api_rate_limiter.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class RateLimitSlidingWindowServiceTest {
    private String ipA = "192.168.100.7";
    private String ipB = "127.100.100.2";

    private RateLimitSlidingWindowService slidingWindowService;

    @BeforeEach
    void setUp() {
        slidingWindowService = new RateLimitSlidingWindowService();
    }

    @Test
    void diffIpDiffQueueTest() {
        for (int i = 0; i < 6; i++) {
            assertTrue(slidingWindowService.tryAcquire(ipA));
        }
        assertFalse(slidingWindowService.tryAcquire(ipA));

        assertTrue(slidingWindowService.tryAcquire(ipB));
    }
}
