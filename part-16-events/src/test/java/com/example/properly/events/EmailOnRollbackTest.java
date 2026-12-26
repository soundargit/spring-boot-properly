package com.example.properly.events;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

import com.example.properly.events.scenarios.emailaftercommit.EmailAfterCommitApplication;
import com.example.properly.events.scenarios.emailnow.EmailNowApplication;
import com.example.properly.events.shop.EmailSender;
import com.example.properly.events.shop.Journal;
import com.example.properly.events.shop.OrderService;
import com.example.properly.events.shop.OutOfStockException;
import org.junit.jupiter.api.Test;

/** Problem 1: an email for an order that was rolled back. */
class EmailOnRollbackTest {

    @Test
    void eventListenerSendsTheEmailBeforeTheRollback() {
        try (var ctx = Scenario.start(EmailNowApplication.class, "p1a")) {
            Throwable thrown = catchThrowable(() -> ctx.getBean(OrderService.class).place("KETTLE", 5));
            ctx.getBean(Journal.class).add("test: place() threw " + thrown.getClass().getSimpleName());

            Scenario.printJournal(ctx);
            long orders = Scenario.count(ctx, "orders");
            var emails = ctx.getBean(EmailSender.class).sent();
            System.out.println("=== @EventListener: orders in database = " + orders + ", emails sent = " + emails);
            assertThat(thrown).isInstanceOf(OutOfStockException.class);
            assertThat(orders).isZero();
            assertThat(emails).hasSize(1);
        }
    }

    @Test
    void transactionalEventListenerWaitsForTheCommit() {
        try (var ctx = Scenario.start(EmailAfterCommitApplication.class, "p1b")) {
            OrderService service = ctx.getBean(OrderService.class);
            Journal journal = ctx.getBean(Journal.class);

            Throwable thrown = catchThrowable(() -> service.place("KETTLE", 5));
            journal.add("test: place(\"KETTLE\", 5) threw " + thrown.getClass().getSimpleName());
            Long id = service.place("KETTLE", 2);
            journal.add("test: place(\"KETTLE\", 2) returned " + id);

            Scenario.printJournal(ctx);
            System.out.println("=== @TransactionalEventListener: orders in database = " + Scenario.count(ctx, "orders")
                    + ", emails sent = " + ctx.getBean(EmailSender.class).sent());
            assertThat(ctx.getBean(EmailSender.class).sent()).containsExactly("Your order " + id + " is confirmed");
        }
    }
}
