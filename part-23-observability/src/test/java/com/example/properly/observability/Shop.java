package com.example.properly.observability;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import io.micrometer.core.instrument.MeterRegistry;
import io.opentelemetry.sdk.testing.exporter.InMemorySpanExporter;
import io.opentelemetry.sdk.trace.SdkTracerProvider;
import io.opentelemetry.sdk.trace.data.SpanData;

import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.server.context.WebServerApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.example.properly.observability.shop.ShopApplication;

/**
 * The shop, started in this JVM with SpringApplication (not @SpringBootTest, which switches tracing export off).
 * Everything it writes to the console is kept, and every span it finishes is kept in memory.
 */
final class Shop implements AutoCloseable {

    @Configuration(proxyBeanMethods = false)
    static class KeepSpans {
        @Bean
        InMemorySpanExporter inMemorySpans() {
            return InMemorySpanExporter.create();
        }
    }

    private static final HttpClient HTTP = HttpClient.newHttpClient();

    private final ConfigurableApplicationContext context;
    private final ByteArrayOutputStream console;
    private final PrintStream originalOut;

    private Shop(ConfigurableApplicationContext context, ByteArrayOutputStream console, PrintStream originalOut) {
        this.context = context;
        this.console = console;
        this.originalOut = originalOut;
    }

    static Shop start(String pricingUrl, String... properties) {
        PrintStream original = System.out;
        ByteArrayOutputStream console = new ByteArrayOutputStream();
        System.setOut(new PrintStream(new Tee(original, console), true, StandardCharsets.UTF_8));
        List<String> props = new ArrayList<>(List.of("server.port=0", "spring.application.name=shop",
                "pricing.url=" + pricingUrl));
        props.addAll(Arrays.asList(properties));
        ConfigurableApplicationContext ctx = new SpringApplicationBuilder(ShopApplication.class, KeepSpans.class)
                .properties(props.toArray(String[]::new)).run();
        return new Shop(ctx, console, original);
    }

    int port() {
        return ((WebServerApplicationContext) context).getWebServer().getPort();
    }

    String get(String path) throws Exception {
        return send(HttpRequest.newBuilder(URI.create("http://localhost:" + port() + path)).build());
    }

    String post(String path) throws Exception {
        return send(HttpRequest.newBuilder(URI.create("http://localhost:" + port() + path))
                .POST(HttpRequest.BodyPublishers.noBody()).build());
    }

    private static String send(HttpRequest request) throws Exception {
        HttpResponse<String> r = HTTP.send(request, HttpResponse.BodyHandlers.ofString());
        return r.statusCode() + " " + r.body();
    }

    /** Pushes the batch processor's queue out, then returns every span the shop exported. */
    List<SpanData> spans() {
        context.getBean(SdkTracerProvider.class).forceFlush().join(10, java.util.concurrent.TimeUnit.SECONDS);
        return context.getBean(InMemorySpanExporter.class).getFinishedSpanItems();
    }

    MeterRegistry meters() {
        return context.getBean(MeterRegistry.class);
    }

    <T> T bean(Class<T> type) {
        return context.getBean(type);
    }

    List<String> consoleLines() {
        return console.toString(StandardCharsets.UTF_8).lines().toList();
    }

    @Override
    public void close() {
        context.close();
        System.setOut(originalOut);
    }

    private static final class Tee extends OutputStream {
        private final OutputStream a, b;
        Tee(OutputStream a, OutputStream b) { this.a = a; this.b = b; }
        @Override public synchronized void write(int c) throws java.io.IOException { a.write(c); b.write(c); }
        @Override public synchronized void write(byte[] buf, int off, int len) throws java.io.IOException {
            a.write(buf, off, len); b.write(buf, off, len);
        }
        @Override public void flush() throws java.io.IOException { a.flush(); b.flush(); }
    }
}
