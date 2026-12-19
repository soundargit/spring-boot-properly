package com.example.properly.cycles.event;

import java.util.ArrayList;
import java.util.List;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

@Service
public class OrderService {
    private final PaymentService payments;
    public final List<Long> paid = new ArrayList<>();

    public OrderService(PaymentService payments) { this.payments = payments; }

    public void checkout(long orderId) { payments.charge(orderId); }

    @EventListener
    void on(PaymentCompleted event) { paid.add(event.orderId()); }
}
