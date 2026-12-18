package com.example.api_rate_limiter.service;

import java.util.ArrayDeque;
import java.util.Iterator;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

import org.springframework.stereotype.Service;

@Service
public class RateLimitSlidingWindowService {
    private final static long TIME_WINDOW_NANO = 60_000_000_000L;
    private final static long MAX_REQUESTS = 6;

    private final ConcurrentHashMap<String, RateLimitSlidingWindow> windowMap = new ConcurrentHashMap<>();

    // Try acquire window
    public boolean tryAcquire(String ipAddress) {
        AtomicBoolean canAcquire = new AtomicBoolean(false);

        windowMap.compute(ipAddress, (key, value) -> {
            if (value == null) {
                canAcquire.set(true);
                System.out.println("Object created");

                Queue<Long> timeStamps = new ArrayDeque<>();
                timeStamps.offer(System.nanoTime());

                return new RateLimitSlidingWindow(
                    TIME_WINDOW_NANO,
                    MAX_REQUESTS,
                    timeStamps
                );
            } else {
                value = slideWindow(value);

                if (value.timeStamps().size() < value.maxRequestPerWindow()) {
                    canAcquire.set(true);

                    System.out.println(value.timeStamps().size());
                    System.out.println(value.maxRequestPerWindow());
                    System.out.println("Size smaller than max request");

                    return value.withTimeStamps(System.nanoTime());
                } else {
                    canAcquire.set(false);
                    System.out.println("Invalid");

                    return value;
                }
            }
        });

        return canAcquire.get();
    }

    // Slide window
    private RateLimitSlidingWindow slideWindow(RateLimitSlidingWindow value) {
        long currentTime = System.nanoTime();

        // Iterator<Long> iterator = value.timeStamps().iterator();

        // while (iterator.hasNext()) {
        //     Long current = iterator.next();
        //     System.out.println(current);

        //     if ((currentTime - current) >= value.timeWindow()) {
        //         System.out.println("Item removed");
        //         iterator.remove();
        //     }
        // }


        while (!value.timeStamps().isEmpty() && (currentTime - value.timeStamps().peek() >= value.timeWindow())) {
            System.out.println(value.timeStamps().peek());
            System.out.println("Item removed");
            value.timeStamps().poll();
        }


        // for (Long item : value.timeStamps()) {
        //     System.out.println(item);
        //     if ((currentTime - item) > value.timeWindow()) {
        //         System.out.println("Item removed");
        //         value.timeStamps().remove(item);
        //     }
        // }

        return value;
    }
}
