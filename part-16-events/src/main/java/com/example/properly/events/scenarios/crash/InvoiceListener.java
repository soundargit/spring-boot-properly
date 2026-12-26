package com.example.properly.events.scenarios.crash;

import com.example.properly.events.shop.InvoiceClient;
import com.example.properly.events.shop.Journal;
import com.example.properly.events.shop.OrderPlaced;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

/** After commit, on another thread, and it takes 2 seconds: the window in which a crash loses the event. */
@Component
public class InvoiceListener {

    private final InvoiceClient invoices;
    private final Journal journal;

    public InvoiceListener(InvoiceClient invoices, Journal journal) { this.invoices = invoices; this.journal = journal; }

    @Async
    @TransactionalEventListener
    public void on(OrderPlaced event) throws InterruptedException {
        journal.add("InvoiceListener: started for order " + event.orderId() + " on " + Thread.currentThread().getName());
        Thread.sleep(2000);                              // a slow call to the invoicing service
        invoices.invoice(event.orderId());
        journal.add("InvoiceListener: invoiced order " + event.orderId());
    }
}
