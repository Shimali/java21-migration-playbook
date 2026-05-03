package com.shimali.modern.util;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.IntStream;

/**
 * Java 21 Virtual Threads (Project Loom)
 *
 * Virtual threads are cheap, lightweight threads managed by the JVM.
 * You can create MILLIONS of them — unlike platform threads (max ~thousands).
 *
 * For I/O-bound Spring Boot microservices (DB calls, REST calls, Kafka):
 *   - Old: ThreadPool with ~200 threads → blocking → low throughput
 *   - New: Virtual threads → non-blocking under the hood → massive throughput
 *
 * Spring Boot 3.2+ enables virtual threads with ONE config line:
 *   spring.threads.virtual.enabled=true
 */
public class VirtualThreadsDemo {

    private static final int TASK_COUNT = 10_000;

    /**
     * Platform threads: expensive, limited by OS.
     * Creating 10,000 platform threads would likely crash the JVM.
     */
    public static long runWithPlatformThreads(int count) throws Exception {
        Instant start = Instant.now();
        // Platform thread pool — limited to ~hundreds
        try (ExecutorService executor = Executors.newFixedThreadPool(200)) {
            List<Future<?>> futures = IntStream.range(0, count)
                    .mapToObj(i -> executor.submit(() -> simulateIoBoundWork()))
                    .toList();
            for (Future<?> f : futures) f.get();
        }
        return Duration.between(start, Instant.now()).toMillis();
    }

    /**
     * Virtual threads: cheap, JVM-managed.
     * Creating 1,000,000 virtual threads is perfectly fine.
     */
    public static long runWithVirtualThreads(int count) throws Exception {
        Instant start = Instant.now();
        // Virtual thread per task executor — scales to millions
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<?>> futures = IntStream.range(0, count)
                    .mapToObj(i -> executor.submit(() -> simulateIoBoundWork()))
                    .toList();
            for (Future<?> f : futures) f.get();
        }
        return Duration.between(start, Instant.now()).toMillis();
    }

    private static void simulateIoBoundWork() {
        try {
            // Simulates a DB query or HTTP call taking 10ms
            Thread.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // Spring Boot 3.2+ - enable in application.yml:
    // spring:
    //   threads:
    //     virtual:
    //       enabled: true
    //
    // That's it. All @Async, Tomcat, and scheduled tasks use virtual threads.
}
