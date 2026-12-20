package com.example.properly.caching;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/** Problem 3: ten requests for the same price arrive together, and the cache is empty. */
@SpringBootTest
class StampedeTest {

    @Autowired PriceService prices;

    @Test
    void withoutSyncEveryRequestLoadsThePrice() throws Exception {
        prices.resetLoads();
        long ms = together(10, () -> prices.slowPrice("HOT-ITEM"));
        System.out.println("=== without sync: 10 requests -> " + prices.loads() + " loads, " + ms + " ms");
        assertThat(prices.loads()).isEqualTo(10);
    }

    @Test
    void withSyncOneRequestLoadsAndTheOthersWait() throws Exception {
        prices.resetLoads();
        long ms = together(10, () -> prices.slowPriceSync("HOT-ITEM"));
        System.out.println("=== with sync = true: 10 requests -> " + prices.loads() + " load, " + ms + " ms");
        assertThat(prices.loads()).isEqualTo(1);
    }

    private static long together(int n, Callable<?> call) throws Exception {
        CountDownLatch go = new CountDownLatch(1);
        try (ExecutorService pool = Executors.newFixedThreadPool(n)) {
            List<Future<?>> futures = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                futures.add(pool.submit(() -> { go.await(); return call.call(); }));
            }
            long start = System.nanoTime();
            go.countDown();
            for (Future<?> f : futures) { f.get(); }
            return (System.nanoTime() - start) / 1_000_000;
        }
    }
}
