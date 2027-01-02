package com.example.properly.observability;

import java.util.List;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** The same log line in Boot's default text format and as structured JSON. */
class LogFormatTest {

    @Test
    void textAndJson() throws Exception {
        try (Pricing pricing = Pricing.start()) {
            String textLine;
            try (Shop shop = Shop.start(pricing.url(), "management.otlp.metrics.export.enabled=false",
                    "management.tracing.sampling.probability=1.0")) {
                shop.get("/orders/41");
                textLine = Logs.containing(shop.consoleLines(), "loading order 41").get(0);
            }
            String jsonLine;
            try (Shop shop = Shop.start(pricing.url(), "management.otlp.metrics.export.enabled=false",
                    "management.tracing.sampling.probability=1.0", "logging.structured.format.console=ecs",
                    "logging.structured.ecs.service.version=1.0.0")) {
                shop.get("/orders/42");
                jsonLine = Logs.containing(shop.consoleLines(), "loading order 42").get(0);
            }
            System.out.println("=== default text format: " + textLine);
            System.out.println("=== logging.structured.format.console=ecs: " + jsonLine);
            List<String> text = List.of(textLine);
            assertThat(text.get(0)).doesNotStartWith("{");
            assertThat(Logs.traceId(jsonLine)).hasSize(32);
        }
    }
}
