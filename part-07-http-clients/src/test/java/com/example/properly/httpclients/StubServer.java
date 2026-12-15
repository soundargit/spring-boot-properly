package com.example.properly.httpclients;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executors;

/** A tiny remote API on a random port, built on the JDK's own HTTP server. */
final class StubServer implements AutoCloseable {

    private final HttpServer server;

    StubServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.setExecutor(Executors.newCachedThreadPool(r -> { Thread t = new Thread(r); t.setDaemon(true); return t; }));
        server.createContext("/rates/GBP", ex -> send(ex, 200, "{\"currency\":\"GBP\",\"rate\":1.27}"));
        server.createContext("/unavailable", ex -> send(ex, 503, "{\"error\":\"maintenance\"}"));
        server.createContext("/echo-header", ex ->
                send(ex, 200, String.valueOf(ex.getRequestHeaders().getFirst("X-Correlation-Id"))));
        server.createContext("/slow", ex -> {            // a downstream that has stopped answering
            try { Thread.sleep(60_000); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            send(ex, 200, "too late");
        });
        server.start();
    }

    String url() {
        return "http://localhost:" + server.getAddress().getPort();
    }

    private static void send(HttpExchange ex, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Content-Type", "application/json");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = ex.getResponseBody()) { out.write(bytes); }
    }

    @Override
    public void close() {
        server.stop(0);
    }
}
