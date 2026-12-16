package com.example.api_rate_limiter.service;

public record RateLimitRecord (
    int requestCount,
    Long windowStartTime
) {
    public RateLimitRecord withRequestCount(int newRequestCount) {
        return new RateLimitRecord(newRequestCount, this.windowStartTime);
    }

    public RateLimitRecord withWindowStartTime(Long newWindowStartTime) {
        return new RateLimitRecord(1, newWindowStartTime);
    }
}
