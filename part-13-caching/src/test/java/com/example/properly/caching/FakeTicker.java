package com.example.properly.caching;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicLong;

import com.github.benmanes.caffeine.cache.Ticker;

/** A clock the test moves by hand, so "a day later" takes no time at all. */
public class FakeTicker implements Ticker {
    private final AtomicLong nanos = new AtomicLong();
    @Override public long read() { return nanos.get(); }
    public void advance(Duration d) { nanos.addAndGet(d.toNanos()); }
}
