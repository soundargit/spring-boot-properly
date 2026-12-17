package com.example.properly.pool;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

/** Cause 2: REQUIRES_NEW inside a transaction. Two requests are enough to jam a pool of two. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ExtendWith(OutputCaptureExtension.class)
class RequiresNewTest extends HttpSupport {

    @Test
    void oneRequestAtATimeIsFine() {
        Reply r = call("POST", "/orders/kettle");
        show("REQUIRES_NEW, 1 request", r.status() + " in " + r.millis() + " ms");
        assertThat(r.status()).isEqualTo(200);
    }

    /**
     * Each request holds one connection and waits for the other's, so both are stuck until a
     * timeout ends it. Usually both fail; sometimes the first one's rollback frees its connection
     * just in time for the other. What is certain: both wait the full timeout, and at least one fails.
     */
    @Test
    void twoConcurrentRequestsAreStuckUntilATimeout(CapturedOutput output) {
        List<Reply> replies = burst(2, "POST", "/orders/kettle").await();
        replies.forEach(r -> show("REQUIRES_NEW, pool 2, 2 requests", r.status() + " in " + r.millis() + " ms"));
        assertThat(replies).allMatch(r -> r.millis() >= 1000);
        assertThat(replies).filteredOn(r -> r.status() == 500).isNotEmpty();

        String log = output.getOut() + output.getErr();
        showLog(log, "Connection is not available", 1);
        showLog(log, "CannotCreateTransactionException", 1);
        // The stack trace names both methods: the inner one asked for a second connection.
        assertThat(log).contains("Could not open JDBC Connection for transaction")
                .contains("com.example.properly.pool.AuditService")
                .contains("com.example.properly.pool.OrderService");
    }

    @Test
    void theFlatVersionServesFourConcurrentRequests() {
        List<Reply> replies = burst(4, "POST", "/orders/mug/flat").await();
        replies.forEach(r -> show("flat, pool 2, 4 requests", r.status() + " in " + r.millis() + " ms"));
        assertThat(replies).allMatch(r -> r.status() == 200);
    }
}
