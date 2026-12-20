package com.example.properly.caching;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import com.example.properly.caching.CustomerService.Customer;

/** Problem 2a: two lookups share the "customers" cache, and both use 42 as the key. */
@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class KeyCollisionTest {

    @Autowired CustomerService customers;

    @Test
    void theLoyaltyCardLookupReturnsTheWrongCustomer() {
        Customer byId = customers.byId(42);                   // Ada, cached under key 42
        Customer byCard = customers.byLoyaltyCard(42);        // should be Grace...
        System.out.println("=== byId(42): " + byId);
        System.out.println("=== byLoyaltyCard(42): " + byCard + "   (card 42 belongs to Grace)");
        assertThat(byCard.name()).isEqualTo("Ada");
    }

    @Test
    void andTheOtherWayRoundTheIdLookupIsWrong() {
        Customer byCard = customers.byLoyaltyCard(42);        // Grace, cached under key 42
        Customer byId = customers.byId(42);                   // should be Ada...
        System.out.println("=== card first, then byId(42): " + byId + "   (customer 42 is Ada)");
        assertThat(byId.name()).isEqualTo("Grace");
    }

    /** Different return types under the same key: the caller gets a ClassCastException. */
    @Test
    void aListMethodSharingTheCacheBlowsUp() {
        customers.byId(42);
        Throwable t = org.assertj.core.api.Assertions.catchThrowable(() -> {
            java.util.List<Customer> inCity = customers.byCity(42);
            inCity.size();
        });
        System.out.println("=== byCity(42) after byId(42): " + t);
        assertThat(t).isInstanceOf(ClassCastException.class);
    }

    @Test
    void withItsOwnCacheEachLookupIsRight() {
        Customer byId = customers.byId(42);
        Customer byCard = customers.byLoyaltyCardFixed(42);
        System.out.println("=== fixed: byId(42)=" + byId.name() + ", byLoyaltyCardFixed(42)=" + byCard.name());
        assertThat(byId.name()).isEqualTo("Ada");
        assertThat(byCard.name()).isEqualTo("Grace");
    }
}
