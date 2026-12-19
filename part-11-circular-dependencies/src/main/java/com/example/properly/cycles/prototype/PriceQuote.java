package com.example.properly.cycles.prototype;

import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

/** Meant to be fresh for every quote: it collects line prices as it goes. */
@Component
@Scope("prototype")
public class PriceQuote {
    public static final AtomicInteger CREATED = new AtomicInteger();
    private long totalPence;

    public PriceQuote() { CREATED.incrementAndGet(); }

    public PriceQuote add(long pence) { totalPence += pence; return this; }

    public long totalPence() { return totalPence; }
}
