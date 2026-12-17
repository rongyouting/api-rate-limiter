package com.example.api_rate_limiter.service;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

public class RateLimitTokenBucketService {
    private static final long REFILL_INTERVAL_NANOSEC = 6_000_000_000L;

    private final ConcurrentHashMap<String, RateLimitTokenBucket> tokenMap = new ConcurrentHashMap<>();

    // Consume token
    public synchronized boolean tryConsume(String ipAddress) {
        AtomicBoolean canConsume = new AtomicBoolean(false);

        tokenMap.compute(ipAddress, (key, value) -> {
            if (value == null) {
                canConsume.set(true);
                return new RateLimitTokenBucket(10, 10, System.nanoTime());
            } else if (value.availableToken() > 0){
                // Refill first before try to consume token
                refill(value);
                canConsume.set(true);
                return value.withAvailableToken(value.availableToken() - 1);
            } else {
                canConsume.set(false);
                return value;
            }
        });

        return canConsume.get();
    }

    // Refill token
    private void refill(RateLimitTokenBucket value) {
        if (value.availableToken() < 10) {
            long elapsedTime = System.nanoTime() - value.lastRefillTime();
            if (elapsedTime >= REFILL_INTERVAL_NANOSEC) {
                int refillToken = Math.toIntExact(elapsedTime / (REFILL_INTERVAL_NANOSEC));
                long leftOverSecInNano = (elapsedTime) % REFILL_INTERVAL_NANOSEC;

                value = new RateLimitTokenBucket(value.availableToken() + refillToken >= 10 ? 10 : value.availableToken() + refillToken, 10, System.nanoTime() + leftOverSecInNano);
            }
        }
    }
}
