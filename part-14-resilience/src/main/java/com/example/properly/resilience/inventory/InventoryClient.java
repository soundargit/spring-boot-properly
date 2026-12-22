package com.example.properly.resilience.inventory;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Component;

/** Calls an inventory service that fails a set number of times before it answers. */
@Component
public class InventoryClient {

    private final AtomicInteger attempts = new AtomicInteger();
    private final List<String> log = new CopyOnWriteArrayList<>();
    private volatile int failuresLeft;
    private volatile long firstAttempt;

    @Retryable                                   // all defaults: any exception, 3 retries, 1 s apart
    public int stock(String sku) {
        int n = attempts.incrementAndGet();
        if (n == 1) firstAttempt = System.nanoTime();
        long at = (System.nanoTime() - firstAttempt) / 1_000_000;
        if (failuresLeft > 0) {
            failuresLeft--;
            log.add("attempt " + n + " at " + at + " ms: failed");
            throw new IllegalStateException("inventory service unavailable");
        }
        log.add("attempt " + n + " at " + at + " ms: returned 12");
        return 12;
    }

    public void failNext(int times) { failuresLeft = times; attempts.set(0); log.clear(); }
    public int attempts() { return attempts.get(); }
    public List<String> log() { return log; }
}
