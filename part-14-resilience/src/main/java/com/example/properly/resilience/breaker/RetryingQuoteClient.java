package com.example.properly.resilience.breaker;

import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Component;

/** Spring Framework 7 only: retry, and nothing that notices the provider is down. */
@Component
public class RetryingQuoteClient {

    private final QuoteService provider = new QuoteService();

    @Retryable(maxRetries = 3, delay = 100)
    public long quote(String postcode) { return provider.quote(postcode); }

    public int providerCalls() { return provider.calls(); }
}
