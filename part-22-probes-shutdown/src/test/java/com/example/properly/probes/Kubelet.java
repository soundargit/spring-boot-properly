package com.example.properly.probes;

import java.time.Duration;

/**
 * A stand-in for the kubelet's probe rule, nothing more: probe every period, and after failureThreshold failed
 * probes in a row, act (restart the container for liveness, remove the pod from the Service for readiness).
 * Kubernetes' defaults are periodSeconds 10 and failureThreshold 3; the tests use a shorter period.
 */
final class Kubelet {

    record Outcome(int actions, long firstActionMs) {}

    /** Probes url until the time is up, and counts how often the rule would have acted. */
    static Outcome watch(String url, Duration period, int failureThreshold, Duration duration, long t0) {
        int failuresInARow = 0, actions = 0;
        long first = -1, end = System.currentTimeMillis() + duration.toMillis();
        while (System.currentTimeMillis() < end) {
            boolean ok = Http.get(url, Duration.ofSeconds(1)).ok();
            failuresInARow = ok ? 0 : failuresInARow + 1;
            if (failuresInARow == failureThreshold) {
                actions++;
                if (first < 0) first = System.currentTimeMillis() - t0;
                failuresInARow = 0;
            }
            try { Thread.sleep(period.toMillis()); } catch (InterruptedException e) { break; }
        }
        return new Outcome(actions, first);
    }
}
