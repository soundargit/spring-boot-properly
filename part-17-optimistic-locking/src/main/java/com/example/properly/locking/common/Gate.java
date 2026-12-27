package com.example.properly.locking.common;

import java.util.concurrent.CyclicBarrier;
import org.springframework.stereotype.Component;

/**
 * Makes two threads meet after both have read the row, before either writes:
 * the timing that happens by chance under load, made certain for a test.
 */
@Component
public class Gate {

    private volatile CyclicBarrier barrier;

    public void open(int parties) { barrier = new CyclicBarrier(parties); }
    public void close() { barrier = null; }

    public void waitForTheOthers() {
        CyclicBarrier b = barrier;
        if (b == null) return;
        try { b.await(); } catch (Exception e) { throw new IllegalStateException(e); }
    }
}
