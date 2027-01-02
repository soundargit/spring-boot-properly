package com.example.properly.observability;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.client.RestClient;

import com.example.properly.observability.shop.ShopApplication;

import static org.assertj.core.api.Assertions.assertThat;

/** In a @SpringBootTest, Boot sets management.tracing.export.enabled=false: no trace header leaves the app. */
@SpringBootTest(classes = ShopApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = { "management.tracing.sampling.probability=1.0", "management.otlp.metrics.export.enabled=false" })
class SpringBootTestDefaultTest {

    @DynamicPropertySource
    static void pricing(DynamicPropertyRegistry registry) {
        registry.add("pricing.url", PricingForSpringBootTest.PRICING::url);
    }

    @LocalServerPort
    int port;

    @Autowired
    org.springframework.core.env.Environment env;

    @Test
    void noTraceHeaderLeavesTheApp() throws Exception {
        RestClient.create("http://localhost:" + port).get().uri("/orders/21").retrieve().body(String.class);
        Thread.sleep(300);
        String line = Logs.containing(PricingForSpringBootTest.PRICING.lines(), "pricing 21 ").get(0);
        System.out.println("=== @SpringBootTest, client from Boot's builder: management.tracing.export.enabled="
                + env.getProperty("management.tracing.export.enabled") + ", pricing got traceparent "
                + Logs.traceparent(line));
        assertThat(Logs.traceparent(line)).isEqualTo("null");
    }
}
