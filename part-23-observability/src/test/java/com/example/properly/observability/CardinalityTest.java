package com.example.properly.observability;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import io.micrometer.core.instrument.Meter;
import io.micrometer.core.instrument.Timer;
import io.micrometer.core.instrument.config.MeterFilter;
import io.opentelemetry.sdk.trace.data.SpanData;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Problem 3: one tag with an unbounded value turns one metric into hundreds of series. */
class CardinalityTest {

    static Pricing pricing;

    static final String[] PROPS = { "logging.structured.format.console=ecs",
            "logging.structured.ecs.service.version=1.0.0", "management.otlp.metrics.export.enabled=false",
            "management.tracing.sampling.probability=1.0" };

    @BeforeAll
    static void start() throws Exception {
        pricing = Pricing.start();
    }

    @AfterAll
    static void stop() {
        pricing.close();
    }

    private static List<Timer> clientTimers(Shop shop) {
        return shop.meters().find("http.client.requests").timers().stream().toList();
    }

    @Test
    void aConcatenatedUriMakesASeriesPerProduct() throws Exception {
        try (Shop shop = Shop.start(pricing.url(), PROPS)) {
            for (int i = 1; i <= 500; i++) shop.get("/products/sku-" + i + "?uri=concat");
            List<Timer> timers = clientTimers(shop);
            long counted = timers.stream().mapToLong(Timer::count).sum();
            List<String> warnings = shop.consoleLines().stream().filter(l -> l.contains("maximum number")).toList();
            System.out.println("=== uri(\"/prices/\" + sku), 500 products:");
            System.out.println("===   http.client.requests series: " + timers.size() + ", first uri tags "
                    + timers.stream().map(t -> t.getId().getTag("uri")).sorted().limit(3).toList());
            System.out.println("===   requests counted in those series: " + counted + " of 500");
            System.out.println("===   warnings logged: " + warnings.size());
            warnings.forEach(w -> System.out.println("===   " + w));
            assertThat(timers).hasSize(100);
            assertThat(counted).isEqualTo(100);
        }
    }

    @Test
    void aTemplateKeepsOneSeries() throws Exception {
        try (Shop shop = Shop.start(pricing.url(), PROPS)) {
            for (int i = 1; i <= 500; i++) shop.get("/products/sku-" + i + "?uri=template");
            List<Timer> timers = clientTimers(shop);
            System.out.println("=== uri(\"/prices/{sku}\", sku), 500 products:");
            System.out.println("===   http.client.requests series: " + timers.size() + " (uri="
                    + timers.get(0).getId().getTag("uri") + "), requests counted: " + timers.get(0).count());
            assertThat(timers).hasSize(1);
            assertThat(timers.get(0).count()).isEqualTo(500);
        }
    }

    private static Set<String> checkoutMeters(Shop shop) {
        return shop.meters().getMeters().stream().map(Meter::getId)
                .filter(id -> id.getName().startsWith("checkout"))
                .map(id -> id.getName() + "(" + id.getTag("customer.id") + ")").collect(Collectors.toSet());
    }

    @Test
    void aCustomerIdAsALowCardinalityKeyValue() throws Exception {
        try (Shop shop = Shop.start(pricing.url(), PROPS)) {
            for (int i = 1; i <= 1000; i++) shop.post("/checkout/c-" + i + "?key=low");
            Set<String> meters = checkoutMeters(shop);
            long timers = shop.meters().find("checkout").timers().size();
            System.out.println("=== lowCardinalityKeyValue(\"customer.id\", ...), 1,000 customers:");
            System.out.println("===   checkout timers: " + timers + ", first tags "
                    + shop.meters().find("checkout").timers().stream().map(t -> t.getId().getTag("customer.id")).sorted().limit(3).toList());
            assertThat(timers).isEqualTo(1000);
        }
    }

    @Test
    void aCustomerIdAsAHighCardinalityKeyValue() throws Exception {
        try (Shop shop = Shop.start(pricing.url(), PROPS)) {
            for (int i = 1; i <= 1000; i++) shop.post("/checkout/c-" + i + "?key=high");
            long timers = shop.meters().find("checkout").timers().size();
            Timer timer = shop.meters().find("checkout").timer();
            List<SpanData> spans = shop.spans().stream().filter(s -> s.getName().equals("checkout")).toList();
            long customersOnSpans = spans.stream()
                    .map(s -> s.getAttributes().get(io.opentelemetry.api.common.AttributeKey.stringKey("customer.id")))
                    .distinct().count();
            System.out.println("=== highCardinalityKeyValue(\"customer.id\", ...), 1,000 customers:");
            System.out.println("===   checkout timers: " + timers + " (tags " + timer.getId().getTags() + "), count " + timer.count());
            System.out.println("===   checkout spans: " + spans.size() + ", with " + customersOnSpans
                    + " different customer.id attributes; example " + spans.get(0).getAttributes());
            assertThat(timers).isEqualTo(1);
            assertThat(customersOnSpans).isEqualTo(1000);
        }
    }

    @Test
    void aMeterFilterCapsWhatSlipsThrough() throws Exception {
        try (Shop shop = Shop.start(pricing.url(), PROPS)) {
            shop.meters().config().meterFilter(
                    MeterFilter.maximumAllowableTags("checkout", "customer.id", 50, MeterFilter.deny()));
            for (int i = 1; i <= 1000; i++) shop.post("/checkout/c-" + i + "?key=low");
            long timers = shop.meters().find("checkout").timers().size();
            System.out.println("=== lowCardinalityKeyValue plus MeterFilter.maximumAllowableTags(\"checkout\", \"customer.id\", 50, deny()):");
            System.out.println("===   checkout timers: " + timers);
            assertThat(timers).isEqualTo(50);
        }
    }
}
