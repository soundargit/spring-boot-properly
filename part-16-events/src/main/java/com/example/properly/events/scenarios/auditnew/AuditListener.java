package com.example.properly.events.scenarios.auditnew;

import com.example.properly.events.shop.AuditEntry;
import com.example.properly.events.shop.AuditRepository;
import com.example.properly.events.shop.Journal;
import com.example.properly.events.shop.OrderPlaced;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class AuditListener {

    private final AuditRepository audit;
    private final Journal journal;

    public AuditListener(AuditRepository audit, Journal journal) { this.audit = audit; this.journal = journal; }

    @Transactional(propagation = Propagation.REQUIRES_NEW)   // a new transaction of its own
    @TransactionalEventListener
    public void on(OrderPlaced event) {
        AuditEntry saved = audit.save(new AuditEntry(event.orderId()));
        journal.add("AuditListener: audit.save(...) returned entry " + saved.getId() + " for order " + event.orderId());
    }
}
