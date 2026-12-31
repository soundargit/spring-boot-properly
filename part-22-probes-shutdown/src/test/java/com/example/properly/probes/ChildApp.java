package com.example.properly.probes;

import java.io.File;
import java.net.ServerSocket;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** The shop in its own JVM, so a test can send it a real SIGTERM (Process.destroy) the way Kubernetes does. */
final class ChildApp implements AutoCloseable {

    final Process process;
    final int port;
    final long startedAt;

    private ChildApp(Process process, int port, long startedAt) {
        this.process = process;
        this.port = port;
        this.startedAt = startedAt;
    }

    static ChildApp start(String... args) throws Exception {
        int port;
        try (ServerSocket s = new ServerSocket(0)) { port = s.getLocalPort(); }
        List<String> cmd = new ArrayList<>(List.of(Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "-cp", System.getProperty("java.class.path"), ShopApplication.class.getName(), "--server.port=" + port));
        cmd.addAll(List.of(args));
        long t = System.currentTimeMillis();
        Process p = new ProcessBuilder(cmd).redirectErrorStream(true)
                .redirectOutput(File.createTempFile("part22-app", ".log")).start();
        return new ChildApp(p, port, t);
    }

    String url(String path) {
        return "http://localhost:" + port + path;
    }

    void awaitReady() throws InterruptedException {
        for (int i = 0; i < 300 && !Http.get(url("/actuator/health/readiness")).ok(); i++) Thread.sleep(100);
    }

    @Override
    public void close() {
        process.destroyForcibly();
    }
}
