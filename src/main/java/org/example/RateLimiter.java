package org.example;

import java.time.Clock;
import java.util.Objects;

public class RateLimiter {

    // Maximum requests allowed per second
    private final int maxRequests;

    // Current one-second window identifier
    private long currentWindow;

    // Number of successfully accepted requests
    // in the current window
    private int requestCount;

    // Clock dependency for controlling time in tests
    private final Clock clock;

    // Constructor
    public RateLimiter(int maxRequests, Clock clock) {

        if (maxRequests <= 0) {
            throw new IllegalArgumentException(
                    "Maximum requests must be greater than zero"
            );
        }

        this.maxRequests = maxRequests;
        this.clock = Objects.requireNonNull(clock, "Clock cannot be null");

        // Initialize the current window
        this.currentWindow = clock.instant().getEpochSecond();

        // Initially, no requests have been accepted
        this.requestCount = 0;
    }

    // Thread-safe request validation
    public synchronized boolean allowRequest() {

        // Get the current second
        long now = clock.instant().getEpochSecond();

        // Check whether a new second has started
        if (now > currentWindow) {
                currentWindow = now;
                requestCount = 0;
            }

        // Check whether the request limit is reached
        if (requestCount < maxRequests) {

            // Accept the request
            requestCount++;

            return true;
        }

        // Reject the request
        return false;
    }
}

