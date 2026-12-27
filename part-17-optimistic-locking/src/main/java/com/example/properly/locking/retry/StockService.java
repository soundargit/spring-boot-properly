package com.example.properly.locking.retry;

import com.example.properly.locking.common.Gate;
import com.example.properly.locking.common.Journal;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Buying one kettle, retried on a version conflict. Each attempt is a new transaction that reads again. */
@Service
public class StockService {

    private final ProductRepository products;
    private final Journal journal;
    private final Gate gate;
    private final Map<String, Integer> attempts = new ConcurrentHashMap<>();   // per buyer (thread)

    public StockService(ProductRepository products, Journal journal, Gate gate) {
        this.products = products; this.journal = journal; this.gate = gate;
    }

    @Retryable(includes = ObjectOptimisticLockingFailureException.class, maxRetries = 5, delay = 10)
    @Transactional
    public void buy(long productId, int quantity) {
        int attempt = attempts.merge(Thread.currentThread().getName(), 1, Integer::sum);
        Product product = products.findById(productId).orElseThrow();
        int before = product.getStock();
        journal.add("attempt " + attempt + ": read stock = " + before + " (version " + product.getVersion() + ")");
        if (attempt == 1) gate.waitForTheOthers();      // both buyers' first attempts collide
        product.setStock(before - quantity);
        journal.add("attempt " + attempt + ": set stock = " + (before - quantity) + ", committing");
    }
}
