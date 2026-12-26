package com.example.properly.modulith.app;

import com.example.properly.modulith.shop.InvoiceClient;
import com.example.properly.modulith.shop.Journal;
import com.example.properly.modulith.shop.OrderPlaced;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

/**
 * @ApplicationModuleListener = @Async + @Transactional(REQUIRES_NEW) + @TransactionalEventListener.
 * With the event publication registry on the classpath, every OrderPlaced is also written to the
 * EVENT_PUBLICATION table, in the same transaction as the order, and marked complete only when
 * this method returns normally.
 */
@Component
public class InvoiceListener {

    private final InvoiceClient invoices;
    private final Journal journal;
    private final long delayMillis;

    public InvoiceListener(InvoiceClient invoices, Journal journal, @Value("${invoice.delay-ms:0}") long delayMillis) {
        this.invoices = invoices;
        this.journal = journal;
        this.delayMillis = delayMillis;
    }

    @ApplicationModuleListener
    public void on(OrderPlaced event) throws InterruptedException {
        journal.add("InvoiceListener: started for order " + event.orderId() + " on " + Thread.currentThread().getName());
        Thread.sleep(delayMillis);                       // a slow call to the invoicing service
        invoices.invoice(event.orderId());
        journal.add("InvoiceListener: invoiced order " + event.orderId());
    }
}
