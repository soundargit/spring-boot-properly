package com.example.properly.cycles.ctor;

import org.springframework.stereotype.Service;

@Service
public class PaymentService {
    private final OrderService orders;

    public PaymentService(OrderService orders) { this.orders = orders; }

    public void charge(long orderId) { orders.markPaid(orderId); }
}
