package com.example.properly.pool;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.zaxxer.hikari.HikariDataSource;
import com.zaxxer.hikari.HikariPoolMXBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;

/** Real HTTP against the running server, fired in bursts, plus the pool's own counters. */
abstract class HttpSupport {

    @Value("${local.server.port}") int port;
    @Autowired HikariDataSource dataSource;

    record Reply(int status, String body, long millis) { }

    private static final java.util.Set<Integer> WARMED = java.util.concurrent.ConcurrentHashMap.newKeySet();

    /** One request per server before measuring, so the first burst doesn't pay for start-up. */
    @org.junit.jupiter.api.BeforeEach
    void warmUp() {
        if (WARMED.add(port)) {
            call("GET", "/report");
        }
    }

    Reply call(String method, String path) {
        long start = System.nanoTime();
        RestClient client = RestClient.builder().baseUrl("http://localhost:" + port)
                .defaultStatusHandler(s -> true, (req, res) -> { }).build();
        ResponseEntity<String> e = ("POST".equals(method) ? client.post() : client.get())
                .uri(path).retrieve().toEntity(String.class);
        return new Reply(e.getStatusCode().value(), e.getBody() == null ? "" : e.getBody(),
                Duration.ofNanos(System.nanoTime() - start).toMillis());
    }

    /** Fires the same request n times at the same moment. */
    Burst burst(int n, String method, String path) {
        CountDownLatch go = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(n);
        List<CompletableFuture<Reply>> futures = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            futures.add(CompletableFuture.supplyAsync(() -> {
                try { go.await(); } catch (InterruptedException e) { throw new IllegalStateException(e); }
                return call(method, path);
            }, pool));
        }
        go.countDown();
        return new Burst(futures, pool);
    }

    record Burst(List<CompletableFuture<Reply>> futures, ExecutorService pool) {
        List<Reply> await() {
            List<Reply> replies = futures.stream().map(CompletableFuture::join)
                    .sorted((a, b) -> Long.compare(a.millis(), b.millis())).toList();
            pool.shutdown();
            return replies;
        }
    }

    HikariPoolMXBean pool() {
        return dataSource.getHikariPoolMXBean();
    }

    static void sleep(long millis) {
        try { Thread.sleep(millis); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }

    static void show(String label, Object value) {
        System.out.println("=== " + label + ": " + value);
    }

    static void showLog(String log, String contains, int max) {
        log.lines().filter(l -> l.contains(contains)).limit(max).forEach(l -> System.out.println("=== log: " + l.trim()));
    }
}
