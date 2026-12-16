package com.example.properly.openinview;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class OrderService {

    private final OrderRepository orders;
    private final EagerOrderRepository eagerOrders;

    OrderService(OrderRepository orders, EagerOrderRepository eagerOrders) {
        this.orders = orders;
        this.eagerOrders = eagerOrders;
    }

    /** Returns the entity. Its lines are still unloaded when the transaction ends. */
    public CustomerOrder find(long id) {
        return orders.findById(id).orElseThrow();
    }

    public List<CustomerOrder> findAll() {
        return orders.findAll();
    }

    /** The fix: fetch what the use case needs and map it before the transaction ends. */
    public OrderView view(long id) {
        return OrderView.of(orders.findWithLines(id).orElseThrow());
    }

    public List<OrderView> views() {
        return orders.findAllWithLines().stream().map(OrderView::of).toList();
    }

    /** The EAGER "fix": a list of order numbers, nothing else needed. */
    public List<String> eagerNumbers() {
        return eagerOrders.findAll().stream().map(EagerOrder::getNumber).toList();
    }
}
