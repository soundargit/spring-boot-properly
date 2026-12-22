package com.example.properly.resilience.layers;

import org.springframework.resilience.annotation.Retryable;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.stereotype.Component;

/** Layer 2: picks the provider and maps errors. Someone added a retry here too. */
@Component
public class PaymentGateway {

    private final PaymentApi api;
    private final AtomicInteger attempts = new AtomicInteger();

    public PaymentGateway(PaymentApi api) { this.api = api; }

    @Retryable(maxRetries = 2, delay = 50)
    public String pay(String orderId) {
        attempts.incrementAndGet();
        return api.charge(orderId);
    }

    public int attempts() { return attempts.get(); }
}
