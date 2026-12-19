package com.example.properly.cycles;

import static com.example.properly.cycles.Apps.*;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.context.ConfigurableApplicationContext;

/** The fixes that remove the cycle, under Spring Boot's default (cycles refused). */
class FixTest {

    @Test
    void extractingTheSharedPartRemovesTheCycle() {
        try (ConfigurableApplicationContext ctx = start(Apps.Extracted.class)) {
            ctx.getBean(com.example.properly.cycles.extracted.OrderService.class).checkout(1);
            show("extracted OrderStatus", "started, checkout works");
        }
    }

    @Test
    void anEventRemovesTheCycle() {
        try (ConfigurableApplicationContext ctx = start(Apps.Event.class)) {
            var orders = ctx.getBean(com.example.properly.cycles.event.OrderService.class);
            orders.checkout(42);
            show("event, orders marked paid", orders.paid);
            assertThat(orders.paid).containsExactly(42L);
        }
    }
}
