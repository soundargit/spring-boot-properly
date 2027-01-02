package com.example.properly.observability;

import java.util.List;

import io.opentelemetry.sdk.trace.data.SpanData;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Problem 2: the trace stops at the HTTP client unless the client comes from Boot's builder. */
class PropagationTest {

    static Pricing pricing;
    static Shop shop;

    @BeforeAll
    static void start() throws Exception {
        pricing = Pricing.start();
        shop = Shop.start(pricing.url(), "logging.structured.format.console=ecs",
                "logging.structured.ecs.service.version=1.0.0", "management.otlp.metrics.export.enabled=false",
                "management.tracing.sampling.probability=1.0");
    }

    @AfterAll
    static void stop() {
        shop.close();
        pricing.close();
    }

    record Hop(String shopTrace, String header, String pricingTrace, List<String> shopSpans) {
    }

    private Hop call(long id, String client) throws Exception {
        String status = shop.get("/orders/" + id + "?client=" + client);
        assertThat(status).startsWith("200");
        String shopLine = Logs.containing(shop.consoleLines(), "loading order " + id).get(0);
        String shopTrace = Logs.traceId(shopLine);
        Thread.sleep(300);
        String pricingLine = Logs.containing(pricing.lines(), "pricing " + id + " ").get(0);
        List<String> spans = shop.spans().stream().filter(s -> s.getTraceId().equals(shopTrace))
                .map(s -> s.getKind() + " '" + s.getName() + "'").sorted().toList();
        return new Hop(shopTrace, Logs.traceparent(pricingLine), Logs.traceId(pricingLine), spans);
    }

    private void print(String label, Hop hop) {
        System.out.println("=== " + label + ":");
        System.out.println("===   shop logged traceId     " + hop.shopTrace());
        System.out.println("===   pricing got traceparent " + hop.header());
        System.out.println("===   pricing logged traceId  " + hop.pricingTrace()
                + (hop.pricingTrace().equals(hop.shopTrace()) ? "  (same trace)" : "  (a new trace)"));
        System.out.println("===   shop spans in that trace: " + hop.shopSpans());
    }

    @Test
    void bootsBuilderCarriesTheTrace() throws Exception {
        Hop hop = call(11, "builder");
        print("client from Boot's RestClient.Builder", hop);
        assertThat(hop.header()).contains(hop.shopTrace());
        assertThat(hop.pricingTrace()).isEqualTo(hop.shopTrace());
        assertThat(hop.shopSpans()).hasSize(2);
    }

    @Test
    void restClientCreateDropsIt() throws Exception {
        Hop hop = call(12, "create");
        print("RestClient.create(url)", hop);
        assertThat(hop.header()).isEqualTo("null");
        assertThat(hop.pricingTrace()).isNotEqualTo(hop.shopTrace());
        assertThat(hop.shopSpans()).hasSize(1);
    }

    @Test
    void theStaticBuilderDropsItToo() throws Exception {
        Hop hop = call(13, "static-builder");
        print("RestClient.builder() (static, not the injected builder)", hop);
        assertThat(hop.header()).isEqualTo("null");
        assertThat(hop.pricingTrace()).isNotEqualTo(hop.shopTrace());
    }

    @Test
    void metricsFollowTheSameRule() throws Exception {
        double before = clientRequests();
        shop.get("/orders/31?client=builder");
        shop.get("/orders/32?client=create");
        shop.get("/orders/33?client=static-builder");
        double after = clientRequests();
        System.out.println("=== one call with each client: http.client.requests count went up by " + (long) (after - before)
                + " (uri tags: " + shop.meters().find("http.client.requests").timers().stream()
                .map(t -> t.getId().getTag("uri")).distinct().toList() + ")");
        assertThat(after - before).isEqualTo(1);
    }

    private static double clientRequests() {
        return shop.meters().find("http.client.requests").timers().stream().mapToLong(t -> t.count()).sum();
    }
}
