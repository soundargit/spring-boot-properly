package com.example.properly.resilience.breaker;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.stereotype.Component;

/** Resilience4j: a circuit breaker named "quotes", configured in properties. */
@Component
public class BreakerQuoteClient {

    private final QuoteService provider = new QuoteService();

    @CircuitBreaker(name = "quotes")
    public long quote(String postcode) { return provider.quote(postcode); }

    public int providerCalls() { return provider.calls(); }
}
