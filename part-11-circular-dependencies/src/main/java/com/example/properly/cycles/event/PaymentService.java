package com.example.properly.cycles.event;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

/** Doesn't know OrderService exists: it announces what happened. */
@Service
public class PaymentService {
    private final ApplicationEventPublisher events;

    public PaymentService(ApplicationEventPublisher events) { this.events = events; }

    public void charge(long orderId) { events.publishEvent(new PaymentCompleted(orderId)); }
}
