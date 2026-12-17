package com.example.properly.pool;

import org.springframework.stereotype.Service;

/**
 * The fix for cause 2: no transaction here, so the two transactions run one after
 * the other and a request never holds more than one connection.
 */
@Service
public class OrderFacade {

    private final OrderService orders;
    private final AuditService audit;

    OrderFacade(OrderService orders, AuditService audit) {
        this.orders = orders;
        this.audit = audit;
    }

    public void place(String item) {
        try {
            orders.insert(item);
            audit.record("order placed: " + item);
        }
        catch (RuntimeException e) {
            audit.record("order failed: " + item);
            throw e;
        }
    }
}
