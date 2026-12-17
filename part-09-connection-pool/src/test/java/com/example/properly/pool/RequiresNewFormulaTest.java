package com.example.properly.pool;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * HikariCP's deadlock formula: pool size = Tn x (Cm - 1) + 1.
 * Two threads (Tn = 2), two connections each (Cm = 2): 2 x 1 + 1 = 3.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.datasource.hikari.maximum-pool-size=3")
class RequiresNewFormulaTest extends HttpSupport {

    @Test
    void threeConnectionsAreEnoughForTwoRequests() {
        List<Reply> replies = burst(2, "POST", "/orders/kettle").await();
        replies.forEach(r -> show("REQUIRES_NEW, pool 3, 2 requests", r.status() + " in " + r.millis() + " ms"));
        assertThat(replies).allMatch(r -> r.status() == 200);
    }

    /**
     * ...and not for three. Tn is the number of concurrent requests, which you don't control.
     * All three outer transactions hold a connection and the inner calls wait, so every request
     * is stuck until a timeout breaks the jam. The request that times out rolls back and frees
     * its connection, which can let the others finish. How many fail is a race (one or two);
     * that all of them wait the full timeout, and at least one fails, is not.
     */
    @Test
    void butNotForThree() {
        List<Reply> replies = burst(3, "POST", "/orders/kettle").await();
        replies.forEach(r -> show("REQUIRES_NEW, pool 3, 3 requests", r.status() + " in " + r.millis() + " ms"));
        assertThat(replies).allMatch(r -> r.millis() >= 1000);
        assertThat(replies).filteredOn(r -> r.status() == 500).isNotEmpty();
    }
}
