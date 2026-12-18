package com.example.api_rate_limiter.filter;

import java.io.IOException;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import com.example.api_rate_limiter.service.RateLimitService;
import com.example.api_rate_limiter.service.RateLimitSlidingWindowService;
import com.example.api_rate_limiter.service.RateLimitTokenBucketService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class RateLimitFilter extends HttpFilter {
    // private final RateLimitService rateLimitService;
    // private final RateLimitTokenBucketService tokenBucketService;
    private final RateLimitSlidingWindowService slidingWindowService;

    public RateLimitFilter(RateLimitSlidingWindowService slidingWindowService) {
        // this.rateLimitService = rateLimitService;
        // this.tokenBucketService = tokenBucketService;
        this.slidingWindowService = slidingWindowService;
    }

    @Override
    public void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws IOException, ServletException {
        // Pre-processing request
        System.out.println("Request Intercepted");
        System.out.println("Remote host: " + request.getRemoteHost());
        System.out.println("Remote IP Address: " + request.getRemoteAddr());
        // boolean isRequestAllowed = rateLimitService.isRequestAllowed(request.getRemoteAddr());
        // boolean isTokenConsumable = tokenBucketService.tryConsume(request.getRemoteAddr());
        boolean isWindowAcquireable = slidingWindowService.tryAcquire(request.getRemoteAddr());

        // if (isRequestAllowed) {
        //     // Passing request to next filter
        //     chain.doFilter(request, response);
        // } else {
        //     // If not allowed
        //     response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        //     response.setContentType("application/json");
        //     response.setCharacterEncoding("UTF-8");
        //     response.getWriter().write("You can only request up to 5 times within 60 seconds, please wait again before another try.");
        // }

        // if (isTokenConsumable) {
        //     chain.doFilter(request, response);
        // } else {
        //     response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        //     response.setContentType("application/json");
        //     response.setCharacterEncoding("UTF-8");
        //     response.getWriter().write("You have consumed all of your tokens, please wait for 6 seconds before sending any requests.");
        // }

        if (isWindowAcquireable) {
            chain.doFilter(request, response);
        } else {
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setContentType("text/html");
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write("Please wait for a while before sending another requests");
        }
    }
}
