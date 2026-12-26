package com.example.properly.modulith;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

import com.example.properly.modulith.app.ModulithApplication;
import com.example.properly.modulith.shop.InvoiceClient;
import com.example.properly.modulith.shop.Journal;
import com.example.properly.modulith.shop.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.modulith.events.IncompleteEventPublications;

/** The failing listener of Problem 3, with the registry: the event is kept, and can be sent again. */
class FailedListenerTest {

    @Test
    void aFailedListenerLeavesAnIncompletePublicationThatCanBeResubmitted() throws Exception {
        try (var ctx = Registry.start(ModulithApplication.class, "jdbc:h2:mem:failed;DB_CLOSE_DELAY=-1")) {
            OrderService service = ctx.getBean(OrderService.class);
            InvoiceClient invoices = ctx.getBean(InvoiceClient.class);
            Journal journal = ctx.getBean(Journal.class);

            Throwable thrown = catchThrowable(() -> service.place("KETTLE", 5));
            journal.add("test: place(\"KETTLE\", 5) threw " + thrown.getClass().getSimpleName());
            Registry.print(ctx, "after the rolled-back order");

            invoices.failNext(1);
            Long id = service.place("KETTLE", 2);
            journal.add("test: place(\"KETTLE\", 2) returned " + id);
            Thread.sleep(500);                                       // the listener runs and fails
            Registry.print(ctx, "after the listener failed");

            ctx.getBean(IncompleteEventPublications.class).resubmitIncompletePublications(p -> true);
            journal.add("test: resubmitted incomplete publications");
            Registry.await(() -> !invoices.invoiced().isEmpty(), 3000);
            Thread.sleep(200);
            Registry.print(ctx, "after resubmitting");

            journal.lines().forEach(l -> System.out.println("=== " + l));
            System.out.println("=== registry: orders = " + Registry.count(ctx, "orders") + ", invoices sent = " + invoices.invoiced());
            assertThat(invoices.invoiced()).containsExactly(id);
        }
    }
}
