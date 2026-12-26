package com.example.properly.events;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

import com.example.properly.events.scenarios.invoice.InvoiceApplication;
import com.example.properly.events.shop.InvoiceClient;
import com.example.properly.events.shop.Journal;
import com.example.properly.events.shop.OrderService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

/** Problem 3: the listener fails after the commit. */
@ExtendWith(OutputCaptureExtension.class)
class FailingListenerTest {

    @Test
    void theEventIsGoneAndNothingRemembersIt(CapturedOutput output) {
        try (var ctx = Scenario.start(InvoiceApplication.class, "p3")) {
            InvoiceClient invoices = ctx.getBean(InvoiceClient.class);
            Journal journal = ctx.getBean(Journal.class);
            invoices.failNext(1);

            Throwable thrown = catchThrowable(() -> ctx.getBean(OrderService.class).place("KETTLE", 2));
            journal.add("test: place() " + (thrown == null ? "returned normally"
                    : "threw " + thrown.getClass().getSimpleName() + ": " + thrown.getMessage()));

            Scenario.printJournal(ctx);
            output.getOut().lines()
                    .filter(l -> l.contains("threw exception") || l.startsWith("java.lang.IllegalStateException"))
                    .forEach(l -> System.out.println("=== log: " + l.replaceFirst("^\\S+\\s+", "")));
            System.out.println("=== failing listener: orders = " + Scenario.count(ctx, "orders")
                    + ", invoices sent = " + invoices.invoiced().size());
            assertThat(Scenario.count(ctx, "orders")).isEqualTo(1);
            assertThat(invoices.invoiced()).isEmpty();
        }
    }
}
