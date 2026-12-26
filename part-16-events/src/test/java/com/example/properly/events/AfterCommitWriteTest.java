package com.example.properly.events;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

import com.example.properly.events.scenarios.audit.AuditApplication;
import com.example.properly.events.scenarios.auditnew.AuditNewApplication;
import com.example.properly.events.scenarios.auditwrongfix.AuditWrongFixApplication;
import com.example.properly.events.shop.OrderService;
import org.junit.jupiter.api.Test;

/** Problem 2: a database write in an AFTER_COMMIT listener. */
class AfterCommitWriteTest {

    @Test
    void theWriteGoesNowhere() {
        try (var ctx = Scenario.start(AuditApplication.class, "p2a")) {
            ctx.getBean(OrderService.class).place("KETTLE", 2);
            Scenario.printJournal(ctx);
            long orders = Scenario.count(ctx, "orders");
            long audit = Scenario.count(ctx, "audit_entry");
            System.out.println("=== AFTER_COMMIT, no transaction: orders = " + orders + ", audit rows = " + audit);
            assertThat(orders).isEqualTo(1);
            assertThat(audit).isZero();
        }
    }

    @Test
    void plainTransactionalIsRefusedAtStartup() {
        Throwable thrown = catchThrowable(() -> Scenario.start(AuditWrongFixApplication.class, "p2b").close());
        Throwable root = thrown;
        while (root.getCause() != null) root = root.getCause();
        System.out.println("=== @Transactional + @TransactionalEventListener: " + root.getClass().getSimpleName()
                + ": " + root.getMessage());
        assertThat(thrown).isNotNull();
    }

    @Test
    void requiresNewCommitsTheWrite() {
        try (var ctx = Scenario.start(AuditNewApplication.class, "p2c")) {
            ctx.getBean(OrderService.class).place("KETTLE", 2);
            Scenario.printJournal(ctx);
            long audit = Scenario.count(ctx, "audit_entry");
            System.out.println("=== AFTER_COMMIT + REQUIRES_NEW: orders = " + Scenario.count(ctx, "orders")
                    + ", audit rows = " + audit);
            assertThat(audit).isEqualTo(1);
        }
    }
}
