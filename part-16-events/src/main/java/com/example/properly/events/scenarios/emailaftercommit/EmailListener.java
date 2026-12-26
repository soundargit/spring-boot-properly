package com.example.properly.events.scenarios.emailaftercommit;

import com.example.properly.events.shop.EmailSender;
import com.example.properly.events.shop.Journal;
import com.example.properly.events.shop.OrderPlaced;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.stereotype.Component;

@Component
public class EmailListener {

    private final EmailSender email;
    private final Journal journal;

    public EmailListener(EmailSender email, Journal journal) { this.email = email; this.journal = journal; }

    @TransactionalEventListener          // runs after the transaction commits (AFTER_COMMIT is the default)
    public void on(OrderPlaced event) {
        email.send("Your order " + event.orderId() + " is confirmed");
        journal.add("EmailListener: sent 'Your order " + event.orderId() + " is confirmed'");
    }
}
