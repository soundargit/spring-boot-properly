package com.example.properly.modulith.shop;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.stereotype.Component;

/** Stands in for an invoicing service. The test can make it fail a set number of times. */
@Component
public class InvoiceClient {

    private final List<Long> invoiced = new CopyOnWriteArrayList<>();
    private volatile int failuresLeft;

    public void invoice(Long orderId) {
        if (failuresLeft > 0) {
            failuresLeft--;
            throw new IllegalStateException("invoicing service unavailable");
        }
        invoiced.add(orderId);
    }

    public void failNext(int times) { failuresLeft = times; }
    public List<Long> invoiced() { return invoiced; }
}
