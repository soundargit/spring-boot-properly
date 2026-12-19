package com.example.properly.cycles.extracted;

import org.springframework.stereotype.Service;

@Service
public class PaymentService {
    private final OrderStatus status;

    public PaymentService(OrderStatus status) { this.status = status; }

    public void charge(long orderId) { status.markPaid(orderId); }
}
