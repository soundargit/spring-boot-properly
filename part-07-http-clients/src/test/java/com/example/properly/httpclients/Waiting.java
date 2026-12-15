package com.example.properly.httpclients;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Supplier;

/** Runs a call on its own thread and reports whether it is still waiting after a deadline. */
final class Waiting {

    record Outcome(boolean stillWaiting, Throwable failure, Duration took) { }

    static Outcome after(Duration deadline, Supplier<?> call) {
        var pool = Executors.newSingleThreadExecutor(r -> { Thread t = new Thread(r); t.setDaemon(true); return t; });
        long start = System.nanoTime();
        CompletableFuture<?> f = CompletableFuture.supplyAsync(call, pool);
        try {
            f.get(deadline.toMillis(), TimeUnit.MILLISECONDS);
            return new Outcome(false, null, Duration.ofNanos(System.nanoTime() - start));
        } catch (TimeoutException e) {
            return new Outcome(true, null, Duration.ofNanos(System.nanoTime() - start));
        } catch (ExecutionException e) {
            return new Outcome(false, e.getCause(), Duration.ofNanos(System.nanoTime() - start));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        } finally {
            pool.shutdownNow();
        }
    }
}
