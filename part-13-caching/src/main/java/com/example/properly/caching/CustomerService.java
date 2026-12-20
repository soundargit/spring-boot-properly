package com.example.properly.caching;

import java.util.Map;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

/** Two lookups that share one cache name. The cache key is just the argument. */
@Service
public class CustomerService {

    public record Customer(long id, String name) { }

    // customer 42 is Ada; loyalty card 42 belongs to Grace (customer 7)
    private static final Map<Long, Customer> BY_ID = Map.of(
            42L, new Customer(42, "Ada"), 7L, new Customer(7, "Grace"));
    private static final Map<Long, Customer> BY_LOYALTY_CARD = Map.of(42L, new Customer(7, "Grace"));

    @Cacheable("customers")
    public Customer byId(long id) {
        return BY_ID.get(id);
    }

    @Cacheable("customers")
    public Customer byLoyaltyCard(long cardNumber) {
        return BY_LOYALTY_CARD.get(cardNumber);
    }

    /** Same cache again, but this one returns a list. */
    @Cacheable("customers")
    public java.util.List<Customer> byCity(long cityId) {
        return java.util.List.of(new Customer(42, "Ada"));
    }

    /** The fix: the second lookup gets a cache of its own. */
    @Cacheable("customersByLoyaltyCard")
    public Customer byLoyaltyCardFixed(long cardNumber) {
        return BY_LOYALTY_CARD.get(cardNumber);
    }
}
