package com.example.properly.resilience.layers;

import org.springframework.resilience.annotation.Retryable;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.stereotype.Component;

/** Layer 1: the use case. And a retry here as well. */
@Component
public class CheckoutService {

    private final PaymentGateway gateway;
    private final AtomicInteger attempts = new AtomicInteger();

    public CheckoutService(PaymentGateway gateway) { this.gateway = gateway; }

    @Retryable(maxRetries = 2, delay = 50)
    public String checkout(String orderId) {
        attempts.incrementAndGet();
        return gateway.pay(orderId);
    }

    public int attempts() { return attempts.get(); }
}
