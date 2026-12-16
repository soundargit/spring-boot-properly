package com.example.properly.openinview;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;

/** Real HTTP against the running server, plus Hibernate's own counters. */
abstract class HttpSupport {

    @Value("${local.server.port}") int port;
    @Autowired EntityManagerFactory emf;

    record Reply(int status, String body, long millis) { }

    Reply get(String path) {
        long start = System.nanoTime();
        ResponseEntity<String> e = RestClient.builder().baseUrl("http://localhost:" + port)
                .defaultStatusHandler(s -> true, (req, res) -> { }).build()
                .get().uri(path).retrieve().toEntity(String.class);
        return new Reply(e.getStatusCode().value(), e.getBody() == null ? "" : e.getBody(),
                Duration.ofNanos(System.nanoTime() - start).toMillis());
    }

    /** Fires the requests at the same moment and waits for all of them. */
    List<Reply> together(String... paths) throws Exception {
        CountDownLatch go = new CountDownLatch(1);
        try (ExecutorService pool = Executors.newFixedThreadPool(paths.length)) {
            List<Future<Reply>> futures = new ArrayList<>();
            for (String p : paths) {
                futures.add(pool.submit(() -> { go.await(); return get(p); }));
            }
            go.countDown();
            List<Reply> replies = new ArrayList<>();
            for (Future<Reply> f : futures) {
                replies.add(f.get());
            }
            return replies;
        }
    }

    Statistics stats() {
        return emf.unwrap(SessionFactory.class).getStatistics();
    }

    static void show(String label, Object value) {
        System.out.println("=== " + label + ": " + value);
    }
}
