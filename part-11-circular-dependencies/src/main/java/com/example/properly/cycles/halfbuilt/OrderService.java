package com.example.properly.cycles.halfbuilt;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OrderService {
    @Autowired PaymentService payments;
    private String currency;

    @PostConstruct
    void init() { currency = "GBP"; }     // set up once this bean is complete

    public String currency() { return currency; }
}
