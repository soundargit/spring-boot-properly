package com.example.properly.events.scenarios.emailnow;

import com.example.properly.events.shop.EmailSender;
import com.example.properly.events.shop.Journal;
import com.example.properly.events.shop.OrderPlaced;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class EmailListener {

    private final EmailSender email;
    private final Journal journal;

    public EmailListener(EmailSender email, Journal journal) { this.email = email; this.journal = journal; }

    @EventListener                       // runs immediately, inside publishEvent(...)
    public void on(OrderPlaced event) {
        email.send("Your order " + event.orderId() + " is confirmed");
        journal.add("EmailListener: sent 'Your order " + event.orderId() + " is confirmed'");
    }
}
