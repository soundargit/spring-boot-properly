package com.example.properly.resilience.breaker;

import java.util.concurrent.atomic.AtomicInteger;

/** The shipping-quote provider. It is down: every call takes 100 ms and fails. */
public class QuoteService {

    private final AtomicInteger calls = new AtomicInteger();

    public long quote(String postcode) {
        calls.incrementAndGet();
        try { Thread.sleep(100); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        throw new IllegalStateException("quote provider timed out");
    }

    public int calls() { return calls.get(); }
}
