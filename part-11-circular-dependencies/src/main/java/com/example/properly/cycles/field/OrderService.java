package com.example.properly.cycles.field;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OrderService {
    @Autowired PaymentService payments;

    public void checkout(long orderId) { payments.charge(orderId); }

    public void markPaid(long orderId) { }
}
