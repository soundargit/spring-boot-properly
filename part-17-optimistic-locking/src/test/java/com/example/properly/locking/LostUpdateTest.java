package com.example.properly.locking;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.properly.locking.common.Gate;
import com.example.properly.locking.common.Journal;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.junit.jupiter.api.Test;

/** Problem 1: two customers each buy one of 10 kettles at the same moment. */
class LostUpdateTest {

    @Test
    void withoutVersionTheSecondWriteSilentlyWins() throws Exception {
        try (var ctx = Apps.start(com.example.properly.locking.unversioned.UnversionedApplication.class, "lu1", false)) {
            Apps.seed(ctx, false);
            var service = ctx.getBean(com.example.properly.locking.unversioned.StockService.class);
            ctx.getBean(Gate.class).open(2);
            Thread a = Apps.buyer("buyer-A", () -> service.buy(1, 1));
            Thread b = Apps.buyer("buyer-B", () -> service.buy(1, 1));
            a.join(); b.join();
            ctx.getBean(Journal.class).add("both buyers returned normally");

            Apps.printJournal(ctx);
            Apps.printUpdates();
            System.out.println("=== no @Version: 2 kettles sold, stock = " + Apps.stock(ctx) + " (expected 8)");
            assertThat(Apps.stock(ctx)).isEqualTo(9);
        }
    }

    @Test
    void withVersionTheSecondWriteFails() throws Exception {
        try (var ctx = Apps.start(com.example.properly.locking.versioned.VersionedApplication.class, "lu2", false)) {
            Apps.seed(ctx, true);
            var service = ctx.getBean(com.example.properly.locking.versioned.StockService.class);
            Journal journal = ctx.getBean(Journal.class);
            List<Throwable> failures = new CopyOnWriteArrayList<>();
            ctx.getBean(Gate.class).open(2);
            Runnable buy = () -> {
                try { service.buy(1, 1); journal.add("committed"); }
                catch (RuntimeException e) { failures.add(e); journal.add("failed: " + e.getClass().getSimpleName()); }
            };
            Thread a = Apps.buyer("buyer-A", buy);
            Thread b = Apps.buyer("buyer-B", buy);
            a.join(); b.join();

            Apps.printJournal(ctx);
            Apps.printUpdates();
            System.out.println("=== message: " + failures.getFirst().getMessage());
            System.out.println("=== @Version: stock = " + Apps.stock(ctx) + ", failures = " + failures.size());
            assertThat(Apps.stock(ctx)).isEqualTo(9);
            assertThat(failures).hasSize(1);
        }
    }
}
