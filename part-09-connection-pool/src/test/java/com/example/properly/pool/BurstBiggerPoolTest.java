package com.example.properly.pool;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/** The same burst of six with one more connection: three per wave, two waves, nobody waits past 1 s. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.datasource.hikari.maximum-pool-size=3")
class BurstBiggerPoolTest extends HttpSupport {

    @Test
    void sixCallersAllSucceedWithThreeConnections() {
        List<Reply> replies = burst(6, "GET", "/report").await();
        replies.forEach(r -> show("pool 3, burst 6", r.status() + " in " + r.millis() + " ms"));
        assertThat(replies).allMatch(r -> r.status() == 200);
    }
}
