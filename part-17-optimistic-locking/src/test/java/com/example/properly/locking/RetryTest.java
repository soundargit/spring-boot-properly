package com.example.properly.locking;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

import com.example.properly.locking.common.Gate;
import com.example.properly.locking.common.Journal;
import com.example.properly.locking.retry.EditService;
import com.example.properly.locking.retry.EditService.ProductEdit;
import com.example.properly.locking.retry.RetryApplication;
import com.example.properly.locking.retry.StockService;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.simple.JdbcClient;

/** Problem 4: retrying after a conflict, the right way and the wrong way. */
class RetryTest {

    @Test
    void retryingTheWholeTransactionReReadsAndBothSalesCount() throws Exception {
        try (var ctx = Apps.start(RetryApplication.class, "rt1", false)) {
            Apps.seed(ctx, true);
            StockService service = ctx.getBean(StockService.class);
            ctx.getBean(Gate.class).open(2);
            Thread a = Apps.buyer("buyer-A", () -> service.buy(1, 1));
            Thread b = Apps.buyer("buyer-B", () -> service.buy(1, 1));
            a.join(); b.join();
            Apps.printJournal(ctx);
            System.out.println("=== @Retryable + @Transactional: stock = " + Apps.stock(ctx));
            assertThat(Apps.stock(ctx)).isEqualTo(8);
        }
    }

    @Test
    void replayingAFormAfterAConflictBringsTheLostUpdateBack() {
        try (var ctx = Apps.start(RetryApplication.class, "rt2", false)) {
            Apps.seed(ctx, true);
            EditService edits = ctx.getBean(EditService.class);
            Journal journal = ctx.getBean(Journal.class);
            JdbcClient jdbc = ctx.getBean(JdbcClient.class);

            // Alice and Bob both opened the form at version 0.
            edits.save(1, 0, new ProductEdit("Kettle", 3999));                       // Alice: price cut
            ProductEdit bobsForm = new ProductEdit("Steel Kettle", 4999);              // Bob: still sees 4999
            Throwable conflict = catchThrowable(() -> edits.save(1, 0, bobsForm));
            journal.add("Bob's save threw " + conflict.getClass().getSimpleName() + "; the 'retry' replays his form");
            edits.saveIgnoringConflicts(1, bobsForm);

            Apps.printJournal(ctx);
            var row = jdbc.sql("select name, price_pence, version from product where id = 1").query().singleRow();
            System.out.println("=== after the replay: " + row);
            assertThat(row.get("PRICE_PENCE")).isEqualTo(4999L);
        }
    }
}
