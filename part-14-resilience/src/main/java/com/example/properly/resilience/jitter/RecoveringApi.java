package com.example.properly.resilience.jitter;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/** A service that had a blip: each caller's first request fails, the retry succeeds. Records when retries arrive. */
public class RecoveringApi {

    private final Map<String, Long> failedAt = new ConcurrentHashMap<>();
    private final List<Long> waits = new CopyOnWriteArrayList<>();
    private final List<Long> retryArrivals = new CopyOnWriteArrayList<>();

    public String call(String caller) {
        long now = System.nanoTime();
        Long failed = failedAt.putIfAbsent(caller, now);
        if (failed == null) {
            throw new IllegalStateException("503 during the blip");
        }
        retryArrivals.add(now);
        waits.add((now - failed) / 1_000_000);              // how long this caller waited before retrying
        return "ok";
    }

    public List<Long> retryArrivals() { return retryArrivals; }
    public List<Long> waits() { return waits; }
}
