package com.example.properly.testcache;

import org.springframework.stereotype.Component;

/** Stands in for a mail gateway, which tests also like to mock. */
@Component
public class EmailSender {
    public void send(String to, String text) {}
}
