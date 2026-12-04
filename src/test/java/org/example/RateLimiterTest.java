package org.example;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.ZoneOffset;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

public class RateLimiterTest {
        @Test
        void shouldAllowRequestsWithinLimit() {

            MutableClock clock = new MutableClock(
                    Instant.parse("2026-12-04T10:00:00Z"),
                    ZoneOffset.UTC
            );

            RateLimiter limiter = new RateLimiter(5, clock);

            assertTrue(limiter.allowRequest());
            assertTrue(limiter.allowRequest());
            assertTrue(limiter.allowRequest());
        }

        @Test
        void shouldRejectRequestsWhenLimitIsReached() {

            MutableClock clock = new MutableClock(
                    Instant.parse("2026-12-04T10:00:00Z"),
                    ZoneOffset.UTC
            );

            RateLimiter limiter = new RateLimiter(3, clock);

            assertTrue(limiter.allowRequest());
            assertTrue(limiter.allowRequest());
            assertTrue(limiter.allowRequest());

            assertFalse(limiter.allowRequest());
        }

        @Test
        void shouldResetCounterWhenSecondChanges() {

            MutableClock clock = new MutableClock(
                    Instant.parse("2026-12-04T10:00:00Z"),
                    ZoneOffset.UTC
            );

            RateLimiter limiter = new RateLimiter(2, clock);

            assertTrue(limiter.allowRequest());
            assertTrue(limiter.allowRequest());

            assertFalse(limiter.allowRequest());

            // Move time forward by one second
            clock.setInstant(
                    Instant.parse("2026-12-04T10:00:01Z")
            );

            assertTrue(limiter.allowRequest());
        }

    @Test
    void shouldNotExceedLimitWithConcurrentRequests() throws InterruptedException {

        int threadCount = 100;
        int limit = 10;

        MutableClock clock = new MutableClock(
                Instant.parse("2026-12-04T10:00:00Z"),
                ZoneOffset.UTC
        );

        RateLimiter limiter = new RateLimiter(limit, clock);

        ExecutorService executor =
                Executors.newFixedThreadPool(threadCount);

        CountDownLatch readyLatch = new CountDownLatch(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);

        AtomicInteger successfulRequests = new AtomicInteger(0);

        try {
            for (int i = 0; i < threadCount; i++) {

                executor.submit(() -> {

                    readyLatch.countDown();

                    try {
                        startLatch.await();

                        if (limiter.allowRequest()) {
                            successfulRequests.incrementAndGet();
                        }

                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();

                    } finally {
                        doneLatch.countDown();
                    }
                });
            }

            assertTrue(
                    readyLatch.await(10, TimeUnit.SECONDS),
                    "Workers did not become ready"
            );

            // Release all workers at approximately the same time.
            startLatch.countDown();

            assertTrue(
                    doneLatch.await(10, TimeUnit.SECONDS),
                    "Workers did not finish"
            );

            assertEquals(limit, successfulRequests.get());

        } finally {
            startLatch.countDown();
            executor.shutdownNow();

            assertTrue(
                    executor.awaitTermination(5, TimeUnit.SECONDS),
                    "Executor did not terminate"
            );
        }
    }

    }


