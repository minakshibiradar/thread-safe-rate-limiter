# Thread-Safe Rate Limiter

## 1. Overview

This project implements a thread-safe rate limiter in Java.

The rate limiter controls how many requests can be successfully processed within a given clock-second window.

It exposes a simple method:

```java
boolean allowRequest();
```

The method returns:
- `true` if the request is allowed.
- `false` if the request limit has been reached.

## 2. Algorithm

This implementation uses the **Fixed Window Counter** algorithm.

For a configured limit of 10 requests per second:

1. The limiter identifies the current clock-second window.
2. It maintains a counter for requests accepted in that window.
3. If the current time moves to a newer second, the counter resets.
4. If the counter is below the configured limit, the request is accepted and the counter is incremented.
5. Otherwise, the request is rejected.

## 3. Thread Safety

The `allowRequest()` method is synchronized.

This ensures that only one thread at a time can execute the critical section containing:
- Current window verification.
- Counter reset.
- Request limit verification.
- Counter increment.

As a result, concurrent requests cannot exceed the configured limit within the same window.

## 4. Project Structure

```text
rate-limiter/
├── src/
│   ├── main/
│   │   └── java/org/example/
│   │       ├── RateLimiter.java
│   │       └── Main.java
│   └── test/
│       └── java/org/example/
│           ├── RateLimiterTest.java
│           └── MutableClock.java
├── pom.xml
└── README.md
```

## 5. Technologies Used

- Java 22
- Maven
- JUnit 5
- Java Concurrency API

## 6. How to Run

Open the project in IntelliJ IDEA and run the Maven test lifecycle.

Alternatively, if Maven is installed and configured:

```bash
mvn clean test
```

## 7. Testing

The project includes tests covering:

- Requests within the configured limit.
- Rejection after reaching the limit.
- Counter reset when the clock advances.
- Zero and negative limit validation.
- Null clock validation.
- A limit of one request.
- Concurrent requests from multiple threads.

## 8. Design Decisions and Assumptions

- The implementation uses fixed clock-second windows.
- The configured request limit must be greater than zero.
- A `Clock` dependency is injected to make time-based behavior deterministic and testable.
- The counter resets only when the clock advances to a newer second.
- Synchronization protects shared mutable state from concurrent access.

## 9. Example

```java
RateLimiter limiter = new RateLimiter(5, Clock.systemUTC());

for (int i = 0; i < 7; i++) {
    System.out.println(limiter.allowRequest());
}
```

Within the same clock-second window, the first five requests can be accepted and subsequent requests rejected.