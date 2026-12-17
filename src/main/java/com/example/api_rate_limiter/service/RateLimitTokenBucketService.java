package com.example.api_rate_limiter.service;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

import org.springframework.stereotype.Service;

@Service
public class RateLimitTokenBucketService {
    private static final long REFILL_INTERVAL_NANOSEC = 6_000_000_000L;
    private static final int MAX_TOKEN_CAPACITY = 10;

    private final ConcurrentHashMap<String, RateLimitTokenBucket> tokenMap = new ConcurrentHashMap<>();

    // Consume token
    public boolean tryConsume(String ipAddress) {
        AtomicBoolean canConsume = new AtomicBoolean(false);

        tokenMap.compute(ipAddress, (key, value) -> {
            if (value == null) {
                canConsume.set(true);
                // Create a new record for the ip, with full token
                return new RateLimitTokenBucket(
                    MAX_TOKEN_CAPACITY,
                    MAX_TOKEN_CAPACITY,
                    System.nanoTime()
                );
            } else {
                // Refill first before try to consume token
                value = refill(value);

                if (value.availableToken() > 0){
                    canConsume.set(true);
                    return value.withAvailableToken(value.availableToken() - 1);
                } else {
                    canConsume.set(false);
                    return value;
                }
            }
        });

        return canConsume.get();
    }

    // Refill token
    private RateLimitTokenBucket refill(RateLimitTokenBucket value) {
        if (value.availableToken() < MAX_TOKEN_CAPACITY) {
            long elapsedTime = System.nanoTime() - value.lastRefillTime();
            if (elapsedTime >= REFILL_INTERVAL_NANOSEC) {
                int refillTokens = Math.toIntExact(elapsedTime / (REFILL_INTERVAL_NANOSEC));
                long completedIntervals = refillTokens * REFILL_INTERVAL_NANOSEC;

                return new RateLimitTokenBucket(
                    value.availableToken() + refillTokens >= MAX_TOKEN_CAPACITY
                        ? MAX_TOKEN_CAPACITY
                        : value.availableToken() + refillTokens,
                    MAX_TOKEN_CAPACITY,
                    value.lastRefillTime() + completedIntervals
                );
            }
        }

        return value;
    }
}
