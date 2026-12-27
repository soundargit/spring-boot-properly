package com.example.properly.locking;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.properly.locking.hot.HotApplication;
import com.example.properly.locking.hot.HotStock;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.function.Consumer;
import org.junit.jupiter.api.Test;
import org.springframework.context.ConfigurableApplicationContext;

/** 20 customers buy the same product at the same moment. */
class HotRowTest {

    static long run(ConfigurableApplicationContext ctx, Consumer<HotStock> buy) throws Exception {
        HotStock stock = ctx.getBean(HotStock.class);
        CountDownLatch go = new CountDownLatch(1);
        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            threads.add(Thread.ofPlatform().name("buyer-" + i).start(() -> {
                try { go.await(); } catch (InterruptedException e) { return; }
                buy.accept(stock);
            }));
        }
        long start = System.nanoTime();
        go.countDown();
        for (Thread t : threads) t.join();
        return (System.nanoTime() - start) / 1_000_000;
    }

    @Test
    void optimisticWithRetriesVersusPessimisticLock() throws Exception {
        try (var ctx = Apps.start(HotApplication.class, "hot1", false)) {
            Apps.seed(ctx, true);
            ctx.getBean(org.springframework.jdbc.core.simple.JdbcClient.class).sql("update product set stock = 100").update();
            long ms = run(ctx, s -> s.buyOptimistic(1));
            HotStock s = ctx.getBean(HotStock.class);
            System.out.println("=== optimistic + retry: 20 buyers, stock 100 -> " + Apps.stock(ctx) + ", attempts = "
                    + s.optimisticAttempts() + " (conflicts = " + (s.optimisticAttempts() - 20) + "), took " + ms + " ms");
            assertThat(Apps.stock(ctx)).isEqualTo(80);
        }
        try (var ctx = Apps.start(HotApplication.class, "hot2", false)) {
            Apps.seed(ctx, true);
            ctx.getBean(org.springframework.jdbc.core.simple.JdbcClient.class).sql("update product set stock = 100").update();
            long ms = run(ctx, s -> s.buyPessimistic(1));
            HotStock s = ctx.getBean(HotStock.class);
            System.out.println("=== pessimistic lock: 20 buyers, stock 100 -> " + Apps.stock(ctx) + ", attempts = "
                    + s.pessimisticAttempts() + ", took " + ms + " ms");
            Apps.printUpdates();
            com.example.properly.locking.common.Sql.STATEMENTS.stream().filter(x -> x.contains("for update")).limit(1)
                    .forEach(x -> System.out.println("=== SQL " + x));
            assertThat(Apps.stock(ctx)).isEqualTo(80);
        }
    }
}
