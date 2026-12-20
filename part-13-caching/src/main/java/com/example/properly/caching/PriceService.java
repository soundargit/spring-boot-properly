package com.example.properly.caching;

import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

/** Prices from a slow pricing system. Every call that reaches the method body counts as a load. */
@Service
public class PriceService {

    public record Price(String sku, long pence) { }

    private final AtomicInteger loads = new AtomicInteger();

    @Cacheable("prices")
    public Price price(String sku) {
        loads.incrementAndGet();
        return new Price(sku, 100);
    }

    /** Same thing, but the pricing system takes 200 ms to answer. */
    @Cacheable("slowPrices")
    public Price slowPrice(String sku) throws InterruptedException {
        loads.incrementAndGet();
        Thread.sleep(200);
        return new Price(sku, 100);
    }

    /** The fix for the stampede: one caller loads, the others wait for its result. */
    @Cacheable(cacheNames = "slowPricesSync", sync = true)
    public Price slowPriceSync(String sku) throws InterruptedException {
        loads.incrementAndGet();
        Thread.sleep(200);
        return new Price(sku, 100);
    }

    /** A method, not a field: callers hold the caching proxy. */
    public int loads() { return loads.get(); }

    public void resetLoads() { loads.set(0); }
}
