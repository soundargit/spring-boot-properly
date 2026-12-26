package com.example.properly.modulith.shop;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Saves the order, announces it, then reserves stock. Only 3 kettles are in stock. */
@Service
public class OrderService {

    private static final int STOCK = 3;

    private final OrderRepository orders;
    private final ApplicationEventPublisher events;
    private final Journal journal;

    public OrderService(OrderRepository orders, ApplicationEventPublisher events, Journal journal) {
        this.orders = orders;
        this.events = events;
        this.journal = journal;
    }

    @Transactional
    public Long place(String item, int quantity) {
        CustomerOrder order = orders.save(new CustomerOrder(item, quantity));
        journal.add("OrderService: saved order " + order.getId() + " (" + quantity + " x " + item + ")");

        events.publishEvent(new OrderPlaced(order.getId(), item, quantity));
        journal.add("OrderService: published OrderPlaced for order " + order.getId());

        if (quantity > STOCK) {
            journal.add("OrderService: only " + STOCK + " in stock, throwing OutOfStockException (rollback)");
            throw new OutOfStockException("only " + STOCK + " " + item + " in stock");
        }
        journal.add("OrderService: place() returns, transaction commits next");
        return order.getId();
    }
}
