package com.example.properly.locking.hot;

import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 20 customers buy at once: optimistic with retries, or a pessimistic row lock. Each holds the row for 20 ms. */
@Service
public class HotStock {

    private final ProductRepository products;
    private final AtomicInteger optimisticAttempts = new AtomicInteger();
    private final AtomicInteger pessimisticAttempts = new AtomicInteger();

    public HotStock(ProductRepository products) { this.products = products; }

    @Retryable(includes = ObjectOptimisticLockingFailureException.class, maxRetries = 50, delay = 5, jitter = 20)
    @Transactional
    public void buyOptimistic(long id) {
        optimisticAttempts.incrementAndGet();
        Product p = products.findById(id).orElseThrow();
        pause(20);                                       // the work between reading and writing
        p.setStock(p.getStock() - 1);
    }

    @Transactional
    public void buyPessimistic(long id) {
        pessimisticAttempts.incrementAndGet();
        Product p = products.findForUpdate(id).orElseThrow();
        pause(20);
        p.setStock(p.getStock() - 1);
    }

    private static void pause(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }

    public int optimisticAttempts() { return optimisticAttempts.get(); }
    public int pessimisticAttempts() { return pessimisticAttempts.get(); }
}
