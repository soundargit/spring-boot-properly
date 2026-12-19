package com.example.properly.cycles.extracted;

import org.springframework.stereotype.Service;

/** The part both services needed, moved out. Depends on neither. */
@Service
public class OrderStatus {
    public void markPaid(long orderId) { }
}
