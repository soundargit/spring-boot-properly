package com.example.properly.resilience;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.properly.resilience.limit.LimitApplication;
import com.example.properly.resilience.limit.ReportApi;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.resilience.InvocationRejectedException;

/** @ConcurrencyLimit: 20 virtual threads, a downstream that takes 5 at a time. */
class ConcurrencyLimitTest {

    @Test
    void blockLetsFiveInAndQueuesTheRest() throws Exception {
        try (var ctx = new SpringApplicationBuilder(LimitApplication.class).web(WebApplicationType.NONE).run();
             var pool = Executors.newVirtualThreadPerTaskExecutor()) {
            ReportApi api = ctx.getBean(ReportApi.class);
            long start = System.nanoTime();
            List<Future<?>> all = new ArrayList<>();
            for (int i = 0; i < 20; i++) all.add(pool.submit(api::generate));
            for (Future<?> f : all) f.get();
            long ms = (System.nanoTime() - start) / 1_000_000;

            final long t0 = start;
            System.out.println("=== @ConcurrencyLimit(5): when each of the 20 calls got in (ms, sorted): "
                    + api.starts().stream().map(t -> (t - t0) / 1_000_000).sorted().toList());
            System.out.println("=== @ConcurrencyLimit(5), 20 calls of 200 ms: max in flight = " + api.maxInFlight()
                    + ", all done in " + ms + " ms");
            assertThat(api.maxInFlight()).isEqualTo(5);
            assertThat(ms).isGreaterThanOrEqualTo(800);
        }
    }

    @Test
    void rejectFailsTheExtraCallersAtOnce() throws Exception {
        try (var ctx = new SpringApplicationBuilder(LimitApplication.class).web(WebApplicationType.NONE).run();
             var pool = Executors.newVirtualThreadPerTaskExecutor()) {
            ReportApi api = ctx.getBean(ReportApi.class);
            AtomicInteger ok = new AtomicInteger();
            AtomicInteger rejected = new AtomicInteger();
            List<Future<?>> all = new ArrayList<>();
            for (int i = 0; i < 20; i++) {
                all.add(pool.submit(() -> {
                    try { api.generateOrReject(); ok.incrementAndGet(); }
                    catch (InvocationRejectedException e) { rejected.incrementAndGet(); }
                }));
            }
            for (Future<?> f : all) f.get();

            System.out.println("=== REJECT policy: succeeded = " + ok.get() + ", rejected = " + rejected.get()
                    + ", max in flight = " + api.maxInFlightRejecting());
            assertThat(api.maxInFlightRejecting()).isLessThanOrEqualTo(5);
            assertThat(rejected.get()).isPositive();
            assertThat(ok.get() + rejected.get()).isEqualTo(20);
        }
    }
}
