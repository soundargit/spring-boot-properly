package com.example.properly.probes;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;

/**
 * Problem 2: a rolling deploy deletes a pod. Kubernetes keeps routing new requests to it for a moment while the
 * endpoint removal spreads, and sends SIGTERM either at once or after a preStop pause. Modelled here as: requests
 * every 50 ms from 0.5 s before the deletion until 1 s after it, plus three 3-second requests in flight at SIGTERM.
 */
class ShutdownTest {

    record Result(Map<String, Integer> quick, List<String> slow, int exitCode, long shutdownMs) {}

    static Result rollingDeploy(long preStopMs, String... props) throws Exception {
        try (ChildApp app = ChildApp.start(props)) {
            app.awaitReady();
            ConcurrentLinkedQueue<String> quick = new ConcurrentLinkedQueue<>();
            try (var exec = Executors.newVirtualThreadPerTaskExecutor()) {
                long deletion = System.currentTimeMillis() + 500;
                long sigterm = deletion + preStopMs;
                long lbStops = deletion + 1000;
                var load = exec.submit(() -> {
                    while (System.currentTimeMillis() < lbStops) {
                        exec.submit(() -> quick.add(RawHttp.get(app.port, "/orders/1", 5000)));
                        Thread.sleep(50);
                    }
                    return null;
                });
                Thread.sleep(Math.max(0, sigterm - 500 - System.currentTimeMillis()));
                long slowStart = System.currentTimeMillis();
                java.util.concurrent.Callable<String> slowRequest = () -> {
                    String outcome = RawHttp.get(app.port, "/slow", 10_000);
                    return outcome + " after " + (System.currentTimeMillis() - slowStart) / 100 * 100 + " ms";
                };
                List<Future<String>> slow = List.of(exec.submit(slowRequest), exec.submit(slowRequest), exec.submit(slowRequest));
                Thread.sleep(Math.max(0, sigterm - System.currentTimeMillis()));
                long term = System.currentTimeMillis();
                app.process.destroy();   // SIGTERM
                boolean exited = app.process.waitFor(40, TimeUnit.SECONDS);
                long shutdownMs = System.currentTimeMillis() - term;
                load.get();
                List<String> slowResults = slow.stream().map(f -> { try { return f.get(); } catch (Exception e) { return e.toString(); } }).toList();
                Thread.sleep(300);
                Map<String, Integer> counts = new TreeMap<>();
                quick.forEach(o -> counts.merge(o, 1, Integer::sum));
                return new Result(counts, slowResults, exited ? app.process.exitValue() : -1, shutdownMs);
            }
        }
    }

    static Result report(String label, long preStopMs, String... props) throws Exception {
        Result r = rollingDeploy(preStopMs, props);
        System.out.println("=== " + label + ":");
        System.out.println("===   requests routed to the pod (every 50 ms until 1 s after deletion): " + r.quick());
        System.out.println("===   the three 3-second requests in flight at SIGTERM: " + r.slow());
        System.out.println("===   SIGTERM to exit: " + r.shutdownMs() + " ms, exit code " + r.exitCode());
        return r;
    }

    @Test
    void immediateShutdown() throws Exception {
        Result r = report("server.shutdown=immediate, SIGTERM at deletion", 0, "--server.shutdown=immediate");
        assertThat(r.slow()).noneMatch(o -> o.startsWith("200"));
    }

    @Test
    void gracefulShutdown() throws Exception {
        Result r = report("Boot's default (graceful), SIGTERM at deletion", 0);
        assertThat(r.slow()).allMatch(o -> o.startsWith("200"));
        assertThat(r.quick()).containsKey("connection refused");
    }

    @Test
    void gracefulShutdownAfterAPreStopPause() throws Exception {
        Result r = report("graceful, preStop pause of 1.5 s before SIGTERM", 1500);
        assertThat(r.slow()).allMatch(o -> o.startsWith("200"));
        assertThat(r.quick()).containsOnlyKeys("200");
    }

    @Test
    void shutdownPhaseShorterThanTheRequests() throws Exception {
        Result r = report("graceful, preStop 1.5 s, spring.lifecycle.timeout-per-shutdown-phase=1s", 1500,
                "--spring.lifecycle.timeout-per-shutdown-phase=1s");
        assertThat(r.slow()).noneMatch(o -> o.startsWith("200"));
    }
}
