package com.example.properly.security;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.stereotype.Service;

@Service
public class OrderService {

    private final Map<Long, CustomerOrder> orders = new ConcurrentHashMap<>(Map.of(
            1L, new CustomerOrder(1, "alice", 4999),
            2L, new CustomerOrder(2, "bob", 12500)));
    private final AtomicLong ids = new AtomicLong(2);

    /** Any authenticated caller who gets past the URL rules can read any order. */
    public Optional<CustomerOrder> find(long id) {
        return Optional.ofNullable(orders.get(id));
    }

    /** The object-level check: only the owner (or an admin) may see the order. Needs @EnableMethodSecurity. */
    @PostAuthorize("returnObject.isEmpty() or returnObject.get().owner() == authentication.name or hasRole('ADMIN')")
    public Optional<CustomerOrder> findChecked(long id) {
        return Optional.ofNullable(orders.get(id));
    }

    /** The other object-level fix: the lookup itself is scoped to the caller. */
    public Optional<CustomerOrder> findOwned(long id, String owner) {
        return find(id).filter(o -> o.owner().equals(owner));
    }

    public CustomerOrder create(String owner, long totalPence) {
        long id = ids.incrementAndGet();
        CustomerOrder order = new CustomerOrder(id, owner, totalPence);
        orders.put(id, order);
        return order;
    }

    public int count() {
        return orders.size();
    }
}
