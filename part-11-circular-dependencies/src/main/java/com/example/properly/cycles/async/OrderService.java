package com.example.properly.cycles.async;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class OrderService {
    @Autowired PaymentService payments;

    public void checkout(long orderId) { payments.charge(orderId); }

    @Async
    public void sendConfirmation(long orderId) { }
}
