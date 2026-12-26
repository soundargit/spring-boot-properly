package com.example.properly.events.scenarios.invoice;

import com.example.properly.events.shop.InvoiceClient;
import com.example.properly.events.shop.Journal;
import com.example.properly.events.shop.OrderPlaced;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class InvoiceListener {

    private final InvoiceClient invoices;
    private final Journal journal;

    public InvoiceListener(InvoiceClient invoices, Journal journal) { this.invoices = invoices; this.journal = journal; }

    @TransactionalEventListener
    public void on(OrderPlaced event) {
        journal.add("InvoiceListener: invoicing order " + event.orderId());
        invoices.invoice(event.orderId());
        journal.add("InvoiceListener: invoiced order " + event.orderId());
    }
}
