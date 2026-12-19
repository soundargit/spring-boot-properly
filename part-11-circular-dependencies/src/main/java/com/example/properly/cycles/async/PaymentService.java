package com.example.properly.cycles.async;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PaymentService {
    @Autowired OrderService orders;

    public void charge(long orderId) { orders.sendConfirmation(orderId); }
}
