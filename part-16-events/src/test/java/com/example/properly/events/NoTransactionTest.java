package com.example.properly.events;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.properly.events.scenarios.emailaftercommit.EmailAfterCommitApplication;
import com.example.properly.events.shop.EmailSender;
import com.example.properly.events.shop.OrderPlaced;
import org.junit.jupiter.api.Test;

/** Pop quiz: a @TransactionalEventListener and an event published with no transaction at all. */
class NoTransactionTest {

    @Test
    void withoutATransactionTheListenerIsSkipped() {
        try (var ctx = Scenario.start(EmailAfterCommitApplication.class, "quiz")) {
            ctx.publishEvent(new OrderPlaced(99L, "KETTLE", 1));
            var sent = ctx.getBean(EmailSender.class).sent();
            System.out.println("=== quiz: publishEvent(OrderPlaced 99) with no transaction -> emails sent = " + sent);
            assertThat(sent).isEmpty();
        }
    }
}
