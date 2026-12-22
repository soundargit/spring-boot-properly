package com.example.properly.resilience;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.properly.resilience.jitter.Callers;
import com.example.properly.resilience.jitter.JitterApplication;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.function.Consumer;
import java.util.function.Function;
import org.junit.jupiter.api.Test;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;

/** 20 callers fail at the same moment. When do their retries arrive? */
class JitterTest {

    private static long[] retryWindow(Consumer<String> call, Function<Void, List<Long>> arrivals) throws Exception {
        CountDownLatch go = new CountDownLatch(1);
        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            String caller = "caller-" + i;
            threads.add(Thread.ofPlatform().start(() -> {
                try { go.await(); } catch (InterruptedException e) { return; }
                call.accept(caller);
            }));
        }
        long start = System.nanoTime();
        go.countDown();
        for (Thread t : threads) t.join();
        List<Long> times = arrivals.apply(null);
        long first = times.stream().mapToLong(t -> t - start).min().orElseThrow() / 1_000_000;
        long last = times.stream().mapToLong(t -> t - start).max().orElseThrow() / 1_000_000;
        return new long[] {times.size(), first, last};
    }

    @Test
    void fixedDelayRetriesArriveTogetherJitterSpreadsThem() throws Exception {
        try (var ctx = new SpringApplicationBuilder(JitterApplication.class).web(WebApplicationType.NONE).run()) {
            Callers callers = ctx.getBean(Callers.class);

            long[] fixed = retryWindow(callers::fixedDelay, v -> callers.fixedApi().retryArrivals());
            long[] jittered = retryWindow(callers::withJitter, v -> callers.jitteredApi().retryArrivals());

            System.out.println("=== delay=500: " + fixed[0] + " retries arrived between " + fixed[1] + " and " + fixed[2]
                    + " ms (window " + (fixed[2] - fixed[1]) + " ms)");
            System.out.println("=== delay=500, jitter=250: " + jittered[0] + " retries arrived between " + jittered[1]
                    + " and " + jittered[2] + " ms (window " + (jittered[2] - jittered[1]) + " ms)");
            System.out.println("=== delay=500, each caller's wait (ms, sorted): "
                    + callers.fixedApi().waits().stream().sorted().toList());
            System.out.println("=== delay=500, jitter=250, each caller's wait (ms, sorted): "
                    + callers.jitteredApi().waits().stream().sorted().toList());
            assertThat(fixed[0]).isEqualTo(20);
            assertThat(jittered[0]).isEqualTo(20);
            assertThat(fixed[2] - fixed[1]).isLessThan(100);
            assertThat(jittered[2] - jittered[1]).isGreaterThan(150);
        }
    }
}
