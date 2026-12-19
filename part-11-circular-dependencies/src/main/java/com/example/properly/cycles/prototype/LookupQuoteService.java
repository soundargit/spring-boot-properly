package com.example.properly.cycles.prototype;

import org.springframework.beans.factory.annotation.Lookup;
import org.springframework.stereotype.Service;

/** The other fix: Spring overrides newQuote() to return a new bean on every call. */
@Service
public abstract class LookupQuoteService {

    @Lookup
    protected abstract PriceQuote newQuote();

    public PriceQuote quote(long... prices) {
        PriceQuote quote = newQuote();
        for (long p : prices) { quote.add(p); }
        return quote;
    }
}
