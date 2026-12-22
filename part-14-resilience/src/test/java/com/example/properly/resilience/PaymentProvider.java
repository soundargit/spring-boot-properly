package com.example.properly.resilience;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * A fake payment provider on a random port. It takes the payment as soon as a request arrives,
 * then answers. It can be told to answer the first request slowly, or to refuse it with a 503.
 */
final class PaymentProvider implements AutoCloseable {

    enum FirstRequest { NORMAL, SLOW, UNAVAILABLE }

    private final HttpServer server;
    private final AtomicInteger requests = new AtomicInteger();
    private final AtomicInteger charges = new AtomicInteger();
    private final Map<String, String> chargeByKey = new ConcurrentHashMap<>();
    private volatile FirstRequest first = FirstRequest.NORMAL;
    private volatile Timeline timeline = new Timeline();

    PaymentProvider() throws IOException {
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.setExecutor(Executors.newCachedThreadPool(r -> { Thread t = new Thread(r); t.setDaemon(true); return t; }));
        server.createContext("/charges", this::charge);
        server.start();
    }

    private void charge(HttpExchange ex) throws IOException {
        int n = requests.incrementAndGet();
        if (n == 1 && first == FirstRequest.UNAVAILABLE) {
            timeline.add("provider: request " + n + " arrived, answered 503, nothing charged");
            send(ex, 503, "provider busy, nothing charged");
            return;
        }
        String key = ex.getRequestHeaders().getFirst("Idempotency-Key");
        int before = charges.get();
        String chargeId = key == null
                ? "ch_" + charges.incrementAndGet()                                     // no key: always a new charge
                : chargeByKey.computeIfAbsent(key, k -> "ch_" + charges.incrementAndGet()); // seen key: the old charge
        boolean charged = charges.get() > before;
        timeline.add("provider: request " + n + " arrived (Idempotency-Key: " + (key == null ? "none" : key) + "), "
                + (charged ? "CHARGED the card: " + chargeId : "key already seen, no new charge, returns " + chargeId));
        if (n == 1 && first == FirstRequest.SLOW) {
            pause(1500);                                                                // charged, but the answer is late
        }
        timeline.add("provider: answer to request " + n + " sent (" + chargeId + ")");
        send(ex, 200, chargeId);
    }

    void firstRequest(FirstRequest behaviour) { first = behaviour; }
    void timeline(Timeline t) { timeline = t; }
    int requests() { return requests.get(); }
    int charges() { return charges.get(); }
    String url() { return "http://localhost:" + server.getAddress().getPort(); }

    private static void pause(long millis) {
        try { Thread.sleep(millis); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }

    private static void send(HttpExchange ex, int status, String body) {
        try {
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            ex.sendResponseHeaders(status, bytes.length);
            try (OutputStream out = ex.getResponseBody()) { out.write(bytes); }
        } catch (IOException clientGaveUp) {
            // the client stopped waiting; the charge has already happened
        }
    }

    @Override
    public void close() { server.stop(0); }
}
