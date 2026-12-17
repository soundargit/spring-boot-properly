package com.example.properly.pool;

import org.springframework.stereotype.Component;

/** A remote call that has a bad day: 2.5 seconds. */
@Component
public class PaymentGateway {

    public String charge(long orderId) {
        try {
            Thread.sleep(2500);
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return "PAID";
    }
}
