package com.example.api_rate_limiter.service;

public record RateLimitTokenBucket(
    int availableToken,
    int maxTokenCapacity,
    long lastRefillTime
    // int ratePerSec
) {
    public RateLimitTokenBucket withAvailableToken(int updatedAvailableToken) {
        return new RateLimitTokenBucket(updatedAvailableToken, this.maxTokenCapacity, this.lastRefillTime);
    }
}
