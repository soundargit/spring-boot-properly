package com.example.properly.resilience.layers;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Component;

/** Layer 3: the HTTP client for the payment provider, which is down. */
@Component
public class PaymentApi {

    private final AtomicInteger calls = new AtomicInteger();
    private final List<Long> callTimes = new CopyOnWriteArrayList<>();

    @Retryable(maxRetries = 2, delay = 50)
    public String charge(String orderId) {
        calls.incrementAndGet();                         // one request reaching the provider
        callTimes.add(System.nanoTime());
        throw new IllegalStateException("503 from payment provider");
    }

    public int calls() { return calls.get(); }
    public List<Long> callTimes() { return callTimes; }
}
