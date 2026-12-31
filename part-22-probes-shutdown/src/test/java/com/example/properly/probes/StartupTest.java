package com.example.properly.probes;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Problem 3: a three-second warm-up, during startup (@PostConstruct) or after it (ApplicationRunner). */
class StartupTest {

    record Timeline(List<String> changes, long livenessUpMs, long readinessUpMs, long wouldRestartAtMs) {}

    /** Polls both probe paths every 100 ms from process start until readiness is 200, noting every change. */
    static Timeline watchStartup(String warmUp) throws Exception {
        try (ChildApp app = ChildApp.start("--shop.warm-up=" + warmUp)) {
            List<String> changes = new ArrayList<>();
            String lastLive = null, lastReady = null;
            long liveUp = -1, readyUp = -1;
            List<long[]> samples = new ArrayList<>();
            while (readyUp < 0 && System.currentTimeMillis() - app.startedAt < 30_000) {
                long t = System.currentTimeMillis() - app.startedAt;
                String live = Http.get(app.url("/actuator/health/liveness")).outcome();
                String ready = Http.get(app.url("/actuator/health/readiness")).outcome();
                if (!live.equals(lastLive)) { changes.add("t=" + t + " ms liveness " + live); lastLive = live; }
                if (!ready.equals(lastReady)) { changes.add("t=" + t + " ms readiness " + ready); lastReady = ready; }
                if (live.equals("200") && liveUp < 0) liveUp = t;
                if (ready.equals("200")) readyUp = t;
                samples.add(new long[] {t, live.equals("200") ? 1 : 0});
                Thread.sleep(100);
            }
            return new Timeline(changes, liveUp, readyUp, wouldRestartAt(samples));
        }
    }

    /** A liveness probe every 2 s from t=0 with failureThreshold 3 and no startup probe: when would it restart the pod? */
    static long wouldRestartAt(List<long[]> samples) {
        int failures = 0;
        for (long probeAt = 0; probeAt <= samples.getLast()[0]; probeAt += 2000) {
            long at = probeAt;
            long[] s = samples.stream().filter(x -> x[0] >= at).findFirst().orElse(samples.getLast());
            failures = s[1] == 1 ? 0 : failures + 1;
            if (failures == 3) return probeAt;
        }
        return -1;
    }

    static Timeline report(String label, String warmUp) throws Exception {
        Timeline t = watchStartup(warmUp);
        System.out.println("=== " + label + ":");
        t.changes().forEach(c -> System.out.println("===   " + c));
        System.out.println("===   a liveness probe every 2 s, failureThreshold 3, no startup probe: "
                + (t.wouldRestartAtMs() < 0 ? "no restart" : "restart at t=" + t.wouldRestartAtMs() + " ms"));
        return t;
    }

    @Test
    void warmUpInPostConstruct() throws Exception {
        Timeline t = report("warm-up in @PostConstruct", "post-construct");
        assertThat(t.wouldRestartAtMs()).isPositive();
    }

    @Test
    void warmUpInAnApplicationRunner() throws Exception {
        Timeline t = report("warm-up in an ApplicationRunner", "runner");
        assertThat(t.readinessUpMs() - t.livenessUpMs()).isGreaterThan(2500);
    }
}
