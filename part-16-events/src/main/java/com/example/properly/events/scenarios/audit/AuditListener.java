package com.example.properly.events.scenarios.audit;

import com.example.properly.events.shop.AuditEntry;
import com.example.properly.events.shop.AuditRepository;
import com.example.properly.events.shop.Journal;
import com.example.properly.events.shop.OrderPlaced;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class AuditListener {

    private final AuditRepository audit;
    private final Journal journal;

    public AuditListener(AuditRepository audit, Journal journal) { this.audit = audit; this.journal = journal; }

    @TransactionalEventListener          // after commit
    public void on(OrderPlaced event) {
        AuditEntry saved = audit.save(new AuditEntry(event.orderId()));
        journal.add("AuditListener: audit.save(...) returned entry " + saved.getId() + " for order " + event.orderId());
    }
}
