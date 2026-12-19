package com.example.properly.cycles.halfbuilt;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PaymentService {
    @Autowired OrderService orders;
    private String currency;

    @PostConstruct
    void init() { currency = orders.currency(); }   // reads from a bean that isn't finished yet

    public String currency() { return currency; }
}
