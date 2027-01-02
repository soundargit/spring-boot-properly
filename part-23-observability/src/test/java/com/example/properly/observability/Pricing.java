package com.example.properly.observability;

import java.io.File;
import java.net.ServerSocket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import com.example.properly.observability.pricing.PricingApplication;

/** The pricing service in its own JVM, with its own logging, so its log lines are its own. */
final class Pricing implements AutoCloseable {

    private final Process process;
    private final File log;
    final int port;

    private Pricing(Process process, File log, int port) {
        this.process = process;
        this.log = log;
        this.port = port;
    }

    static Pricing start(String... args) throws Exception {
        int port;
        try (ServerSocket s = new ServerSocket(0)) { port = s.getLocalPort(); }
        List<String> cmd = new ArrayList<>(List.of(Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "-cp", System.getProperty("java.class.path"), PricingApplication.class.getName(),
                "--server.port=" + port, "--spring.application.name=pricing", "--spring.main.banner-mode=off",
                "--logging.structured.format.console=ecs", "--management.tracing.sampling.probability=1.0"));
        cmd.addAll(List.of(args));
        File log = File.createTempFile("part23-pricing", ".log");
        Process p = new ProcessBuilder(cmd).redirectErrorStream(true).redirectOutput(log).start();
        Pricing pricing = new Pricing(p, log, port);
        pricing.awaitUp();
        return pricing;
    }

    String url() {
        return "http://localhost:" + port;
    }

    private void awaitUp() throws Exception {
        HttpClient http = HttpClient.newHttpClient();
        for (int i = 0; i < 300; i++) {
            try {
                HttpResponse<String> r = http.send(HttpRequest.newBuilder(URI.create(url() + "/actuator/health")).build(),
                        HttpResponse.BodyHandlers.ofString());
                if (r.statusCode() == 200) return;
            } catch (java.io.IOException notYet) {
                // still starting
            }
            Thread.sleep(100);
        }
        throw new IllegalStateException("pricing did not start: " + Files.readString(log.toPath()));
    }

    List<String> lines() throws Exception {
        return Files.readAllLines(log.toPath());
    }

    @Override
    public void close() {
        process.destroyForcibly();
    }
}
