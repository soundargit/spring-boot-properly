package com.example.properly.cycles.prototype;

import org.springframework.stereotype.Service;

/** The bug: one PriceQuote is injected once, so every quote shares it. */
@Service
public class QuoteService {
    private final PriceQuote quote;

    public QuoteService(PriceQuote quote) { this.quote = quote; }

    public PriceQuote quote(long... prices) {
        for (long p : prices) { quote.add(p); }
        return quote;
    }
}
