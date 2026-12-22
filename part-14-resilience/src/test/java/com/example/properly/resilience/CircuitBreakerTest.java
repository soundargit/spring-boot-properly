package com.example.properly.resilience;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.properly.resilience.breaker.BreakerApplication;
import com.example.properly.resilience.breaker.BreakerQuoteClient;
import com.example.properly.resilience.breaker.RetryingQuoteClient;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import org.junit.jupiter.api.Test;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

/** The provider is down. 10 requests, one after another: retry alone versus a circuit breaker. */
class CircuitBreakerTest {

    private static ConfigurableApplicationContext start() {
        return new SpringApplicationBuilder(BreakerApplication.class)
                .web(WebApplicationType.NONE)
                .properties(
                        "resilience4j.circuitbreaker.instances.quotes.sliding-window-size=10",
                        "resilience4j.circuitbreaker.instances.quotes.minimum-number-of-calls=5",
                        "resilience4j.circuitbreaker.instances.quotes.failure-rate-threshold=50",
                        "resilience4j.circuitbreaker.instances.quotes.wait-duration-in-open-state=30s")
                .run();
    }

    /** Runs 10 requests and returns how long each took and which exception it ended with. */
    private static List<String> tenRequests(Consumer<String> call) {
        return tenRequests(call, () -> "", () -> 0);
    }

    private static List<String> tenRequests(Consumer<String> call, java.util.function.Supplier<String> after,
                                            java.util.function.IntSupplier providerCalls) {
        List<String> results = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            long start = System.nanoTime();
            String outcome;
            try { call.accept("SL6 1AA"); outcome = "ok"; }
            catch (RuntimeException e) { outcome = e.getClass().getSimpleName(); }
            results.add("request " + i + ": " + outcome + " after " + (System.nanoTime() - start) / 1_000_000 + " ms"
                    + ", provider calls so far = " + providerCalls.getAsInt() + after.get());
        }
        return results;
    }

    @Test
    void retryAloneKeepsCallingAProviderThatIsDown() {
        try (var ctx = start()) {
            RetryingQuoteClient client = ctx.getBean(RetryingQuoteClient.class);

            long start = System.nanoTime();
            List<String> results = tenRequests(client::quote, () -> "", client::providerCalls);
            long ms = (System.nanoTime() - start) / 1_000_000;

            results.forEach(r -> System.out.println("=== retry only, " + r));
            System.out.println("=== retry only: provider calls = " + client.providerCalls() + ", total " + ms + " ms");
            assertThat(client.providerCalls()).isEqualTo(40);
        }
    }

    @Test
    void aCircuitBreakerStopsCallingAndFailsFast() {
        try (var ctx = start()) {
            BreakerQuoteClient client = ctx.getBean(BreakerQuoteClient.class);
            var breaker = ctx.getBean(CircuitBreakerRegistry.class).circuitBreaker("quotes");

            long start = System.nanoTime();
            List<String> results = tenRequests(client::quote,
                    () -> ", failure rate = " + breaker.getMetrics().getFailureRate() + " %, breaker " + breaker.getState(),
                    client::providerCalls);
            long ms = (System.nanoTime() - start) / 1_000_000;

            results.forEach(r -> System.out.println("=== breaker, " + r));
            System.out.println("=== breaker: provider calls = " + client.providerCalls() + ", total " + ms
                    + " ms, state = " + breaker.getState());
            assertThat(client.providerCalls()).isEqualTo(5);
            assertThat(results.get(9)).contains(CallNotPermittedException.class.getSimpleName());
            assertThat(breaker.getState().name()).isEqualTo("OPEN");
        }
    }
}
