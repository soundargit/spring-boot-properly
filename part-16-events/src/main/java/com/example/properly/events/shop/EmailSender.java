package com.example.properly.events.shop;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.stereotype.Component;

/** Stands in for a mail server: remembers every email "sent". */
@Component
public class EmailSender {

    private final List<String> sent = new CopyOnWriteArrayList<>();

    public void send(String text) { sent.add(text); }

    public List<String> sent() { return sent; }
}
