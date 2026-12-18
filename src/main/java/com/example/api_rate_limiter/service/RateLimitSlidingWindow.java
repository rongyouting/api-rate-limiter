package com.example.api_rate_limiter.service;

import java.util.Queue;

public record RateLimitSlidingWindow(
    long timeWindow,
    long maxRequestPerWindow,
    Queue<Long> timeStamps
) {
    public RateLimitSlidingWindow withTimeStamps(Long newTimeStamps) {
        this.timeStamps.add(newTimeStamps);
        return new RateLimitSlidingWindow(
            this.timeWindow,
            this.maxRequestPerWindow,
            timeStamps
        );
    }
}
