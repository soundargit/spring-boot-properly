package com.example.properly.observability;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** The OpenTelemetry starter also pushes metrics over OTLP, to localhost:4318 unless told otherwise. */
class OtlpMetricsTest {

    static Pricing pricing;

    @BeforeAll
    static void start() throws Exception {
        pricing = Pricing.start();
    }

    @AfterAll
    static void stop() {
        pricing.close();
    }

    private static final Pattern MESSAGE = Pattern.compile("\"level\":\"(\\w+)\".*?\"message\":\"(Failed to export[^\"]*)\"");

    private static List<String> exportErrors(Shop shop) {
        return shop.consoleLines().stream().filter(l -> l.contains("Failed to export")).map(l -> {
            Matcher m = MESSAGE.matcher(l);
            return m.find() ? m.group(1) + " " + m.group(2) : l;
        }).toList();
    }

    @Test
    void noUrlMeansLocalhost4318() throws Exception {
        try (Shop shop = Shop.start(pricing.url(), "logging.structured.format.console=ecs",
                "logging.structured.ecs.service.version=1.0.0", "management.otlp.metrics.export.step=1s")) {
            shop.get("/orders/1");
            Thread.sleep(3500);
            List<String> errors = exportErrors(shop);
            System.out.println("=== OpenTelemetry starter, no OTLP metrics URL, step=1s, 3.5 s:");
            System.out.println("===   export errors logged: " + errors.size() + ", first: " + errors.get(0));
            assertThat(errors).isNotEmpty();
        }
    }

    @Test
    void aUrlSendsThemToTheCollector() throws Exception {
        try (Collector collector = new Collector();
             Shop shop = Shop.start(pricing.url(), "logging.structured.format.console=ecs",
                     "logging.structured.ecs.service.version=1.0.0", "management.otlp.metrics.export.step=1s",
                     "management.otlp.metrics.export.url=" + collector.url("/v1/metrics"))) {
            shop.get("/orders/1");
            Thread.sleep(3500);
            List<Collector.Received> posts = collector.at("/v1/metrics");
            System.out.println("=== management.otlp.metrics.export.url set, step=1s, 3.5 s:");
            System.out.println("===   posts the collector received at /v1/metrics: " + posts.size()
                    + " (" + posts.get(0).contentType() + "), export errors logged: " + exportErrors(shop).size());
            assertThat(posts).isNotEmpty();
            assertThat(exportErrors(shop)).isEmpty();
        }
    }
}
