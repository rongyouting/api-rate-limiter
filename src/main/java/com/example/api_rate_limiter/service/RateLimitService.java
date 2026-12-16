package com.example.api_rate_limiter.service;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

import org.springframework.stereotype.Service;

@Service
public class RateLimitService {
    private static final int MAX_REQUEST_PER_MIN = 5;
    private static final int WINDOW_DURATION_SEC = 60;
    private static final long NANO_TO_SEC = 1_000_000_000L;
    private static final long WINDOW_DURATION_NANOS = WINDOW_DURATION_SEC * NANO_TO_SEC;

    private final ConcurrentHashMap<String, RateLimitRecord> ipMap = new ConcurrentHashMap<>();

    public boolean isRequestAllowed(String ipAddress) {
        AtomicBoolean allowed = new AtomicBoolean(false);

        ipMap.compute(ipAddress, (key, value) -> {
            // New ip address
            if (value == null) {
                allowed.set(true);
                return new RateLimitRecord(1, System.nanoTime());
            } else {
                long elapsedTime = System.nanoTime() - value.windowStartTime();

                if (elapsedTime >= WINDOW_DURATION_NANOS) {
                    allowed.set(true);
                    return new RateLimitRecord(1, System.nanoTime());
                } else if (value.requestCount() < MAX_REQUEST_PER_MIN) {
                    allowed.set(true);
                    return value.withRequestCount(value.requestCount() + 1);
                // Has rateLimitRecord, within 60 sec, request count more than 5
                } else {
                    allowed.set(false);
                    return value;
                }
            }
        });
        return allowed.get();
    }
}
