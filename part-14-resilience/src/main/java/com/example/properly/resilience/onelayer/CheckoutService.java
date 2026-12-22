package com.example.properly.resilience.onelayer;

import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.stereotype.Component;

/** Layer 1: the use case. No retry. */
@Component
public class CheckoutService {

    private final PaymentGateway gateway;
    private final AtomicInteger attempts = new AtomicInteger();

    public CheckoutService(PaymentGateway gateway) { this.gateway = gateway; }

    public String checkout(String orderId) {
        attempts.incrementAndGet();
        return gateway.pay(orderId);
    }

    public int attempts() { return attempts.get(); }
}
