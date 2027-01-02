package com.example.properly.observability;

import java.util.List;
import java.util.stream.Collectors;

import io.opentelemetry.api.trace.SpanKind;
import io.opentelemetry.sdk.trace.data.SpanData;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Problem 1: every log line has a trace ID, but most of those traces were never exported.
 * Boot samples 10% of traces by default, and the Boot 3 property names for the OTLP endpoint are no longer read.
 */
class SamplingTest {

    static Pricing pricing;

    static final String[] QUIET = { "logging.structured.format.console=ecs", "logging.structured.ecs.service.version=1.0.0",
            "management.otlp.metrics.export.enabled=false" };

    @BeforeAll
    static void startPricing() throws Exception {
        pricing = Pricing.start();
    }

    @AfterAll
    static void stopPricing() {
        pricing.close();
    }

    static String[] with(String... more) {
        String[] all = new String[QUIET.length + more.length];
        System.arraycopy(QUIET, 0, all, 0, QUIET.length);
        System.arraycopy(more, 0, all, QUIET.length, more.length);
        return all;
    }

    @Test
    void bootSamplesOneTraceInTen() throws Exception {
        int before = Logs.containing(pricing.lines(), "pricing ").size();
        try (Shop shop = Shop.start(pricing.url(), with())) {
            for (int i = 1; i <= 100; i++) shop.get("/orders/" + i);

            List<String> logged = Logs.containing(shop.consoleLines(), "loading order");
            long withTraceId = logged.stream().filter(l -> Logs.traceId(l) != null).count();
            long distinct = logged.stream().map(Logs::traceId).distinct().count();
            List<SpanData> serverSpans = shop.spans().stream().filter(s -> s.getKind() == SpanKind.SERVER).toList();
            Thread.sleep(300);
            List<String> priced = Logs.containing(pricing.lines(), "pricing ").subList(before, before + 100);
            long sampledHeaders = priced.stream().map(Logs::traceparent).filter(Logs::sampledFlag).count();

            System.out.println("=== Boot's default sampling, 100 requests to GET /orders/{id}:");
            System.out.println("===   shop log lines with a traceId: " + withTraceId + " of " + logged.size()
                    + " (" + distinct + " different trace IDs)");
            System.out.println("===   example: " + logged.get(0));
            System.out.println("===   server spans the shop exported: " + serverSpans.size() + " of 100");
            System.out.println("===   traceparent headers sent to pricing with the sampled flag: " + sampledHeaders + " of 100");
            System.out.println("===   example unsampled header: " + priced.stream().map(Logs::traceparent)
                    .filter(t -> !Logs.sampledFlag(t)).findFirst().orElse("none"));

            assertThat(withTraceId).isEqualTo(100);
            assertThat(serverSpans.size()).isBetween(1, 30);
            assertThat(sampledHeaders).isEqualTo(serverSpans.size());
        }
    }

    @Test
    void probabilityOneExportsEveryTrace() throws Exception {
        try (Shop shop = Shop.start(pricing.url(), with("management.tracing.sampling.probability=1.0"))) {
            for (int i = 1; i <= 100; i++) shop.get("/orders/" + i);
            List<SpanData> spans = shop.spans();
            long server = spans.stream().filter(s -> s.getKind() == SpanKind.SERVER).count();
            long client = spans.stream().filter(s -> s.getKind() == SpanKind.CLIENT).count();
            System.out.println("=== management.tracing.sampling.probability=1.0, 100 requests:");
            System.out.println("===   server spans exported: " + server + " of 100, client spans (calls to pricing): " + client);
            assertThat(server).isEqualTo(100);
            assertThat(client).isEqualTo(100);
        }
    }

    @Test
    void theBoot3EndpointPropertyIsIgnored() throws Exception {
        try (Collector collector = new Collector()) {
            try (Shop shop = Shop.start(pricing.url(), with("management.tracing.sampling.probability=1.0",
                    "management.otlp.tracing.endpoint=" + collector.url("/v1/traces")))) {
                for (int i = 1; i <= 5; i++) shop.get("/orders/" + i);
                shop.spans();
                List<String> mentions = shop.consoleLines().stream().filter(l -> l.contains("otlp.tracing")).toList();
                System.out.println("=== management.otlp.tracing.endpoint (the Boot 3 name), 5 requests:");
                System.out.println("===   posts the collector received at /v1/traces: " + collector.at("/v1/traces").size());
                System.out.println("===   log lines mentioning the property: " + mentions.size());
                assertThat(collector.at("/v1/traces")).isEmpty();
            }
            try (Shop shop = Shop.start(pricing.url(), with("management.tracing.sampling.probability=1.0",
                    "management.opentelemetry.tracing.export.otlp.endpoint=" + collector.url("/v1/traces")))) {
                for (int i = 1; i <= 5; i++) shop.get("/orders/" + i);
                shop.spans();
                List<Collector.Received> posts = collector.at("/v1/traces");
                System.out.println("=== management.opentelemetry.tracing.export.otlp.endpoint (the Boot 4 name), 5 requests:");
                System.out.println("===   posts the collector received at /v1/traces: " + posts.size() + ", content types "
                        + posts.stream().map(Collector.Received::contentType).collect(Collectors.toSet())
                        + ", " + posts.stream().mapToInt(Collector.Received::bytes).sum() + " bytes");
                assertThat(posts).isNotEmpty();
            }
        }
    }
}
