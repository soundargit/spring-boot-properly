package com.example.properly.resilience.limit;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

/** Counts calls in progress and remembers the highest count. */
public class InFlight {

    private final AtomicInteger now = new AtomicInteger();
    private final AtomicInteger max = new AtomicInteger();
    private final List<Long> starts = new CopyOnWriteArrayList<>();

    public void run(long millis) {
        starts.add(System.nanoTime());
        max.accumulateAndGet(now.incrementAndGet(), Math::max);
        try { Thread.sleep(millis); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        finally { now.decrementAndGet(); }
    }

    public int max() { return max.get(); }
    public List<Long> starts() { return starts; }
}
