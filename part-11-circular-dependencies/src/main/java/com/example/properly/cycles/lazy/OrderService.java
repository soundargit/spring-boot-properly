package com.example.properly.cycles.lazy;

import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

@Service
public class OrderService {
    private final PaymentService payments;

    public OrderService(@Lazy PaymentService payments) { this.payments = payments; }

    public PaymentService payments() { return payments; }

    public void checkout(long orderId) { payments.charge(orderId); }

    public void markPaid(long orderId) { }
}
