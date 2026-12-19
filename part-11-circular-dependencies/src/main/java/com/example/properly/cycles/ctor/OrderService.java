package com.example.properly.cycles.ctor;

import org.springframework.stereotype.Service;

@Service
public class OrderService {
    private final PaymentService payments;

    public OrderService(PaymentService payments) { this.payments = payments; }

    public void checkout(long orderId) { payments.charge(orderId); }

    public void markPaid(long orderId) { }
}
