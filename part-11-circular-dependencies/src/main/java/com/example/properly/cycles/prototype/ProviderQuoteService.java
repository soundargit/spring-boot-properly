package com.example.properly.cycles.prototype;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

/** The fix: ask the container for a new one each time. */
@Service
public class ProviderQuoteService {
    private final ObjectProvider<PriceQuote> quotes;

    public ProviderQuoteService(ObjectProvider<PriceQuote> quotes) { this.quotes = quotes; }

    public PriceQuote quote(long... prices) {
        PriceQuote quote = quotes.getObject();
        for (long p : prices) { quote.add(p); }
        return quote;
    }
}
