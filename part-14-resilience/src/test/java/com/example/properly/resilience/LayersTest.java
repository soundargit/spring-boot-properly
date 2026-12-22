package com.example.properly.resilience;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;

/** Problem 3: retries at every layer multiply. */
class LayersTest {

    /** Prints the provider calls in groups of three: one group per run of PaymentApi's own retries. */
    private static void printCalls(java.util.List<Long> times) {
        long first = times.getFirst();
        for (int i = 0; i < times.size(); i += 3) {
            StringBuilder row = new StringBuilder("=== calls " + (i + 1) + " to " + Math.min(i + 3, times.size()) + " at");
            for (int j = i; j < Math.min(i + 3, times.size()); j++) {
                row.append(' ').append((times.get(j) - first) / 1_000_000).append(" ms");
                if (j < Math.min(i + 3, times.size()) - 1) row.append(',');
            }
            System.out.println(row);
        }
    }

    @Test
    void threeLayersOfThreeAttemptsMake27Calls() {
        try (var ctx = new SpringApplicationBuilder(com.example.properly.resilience.layers.LayersApplication.class)
                .web(WebApplicationType.NONE).run()) {
            var checkout = ctx.getBean(com.example.properly.resilience.layers.CheckoutService.class);
            var api = ctx.getBean(com.example.properly.resilience.layers.PaymentApi.class);

            long start = System.nanoTime();
            assertThatThrownBy(() -> checkout.checkout("7")).hasMessage("503 from payment provider");
            long ms = (System.nanoTime() - start) / 1_000_000;

            var gateway = ctx.getBean(com.example.properly.resilience.layers.PaymentGateway.class);
            printCalls(api.callTimes());
            System.out.println("=== retry at 3 layers: checkout attempts = " + checkout.attempts()
                    + ", gateway attempts = " + gateway.attempts() + ", provider calls = " + api.calls() + ", took " + ms + " ms");
            assertThat(checkout.attempts()).isEqualTo(3);
            assertThat(gateway.attempts()).isEqualTo(9);
            assertThat(api.calls()).isEqualTo(27);
        }
    }

    @Test
    void oneLayerMakesThreeCalls() {
        try (var ctx = new SpringApplicationBuilder(com.example.properly.resilience.onelayer.LayersApplication.class)
                .web(WebApplicationType.NONE).run()) {
            var checkout = ctx.getBean(com.example.properly.resilience.onelayer.CheckoutService.class);
            var api = ctx.getBean(com.example.properly.resilience.onelayer.PaymentApi.class);

            long start = System.nanoTime();
            assertThatThrownBy(() -> checkout.checkout("7")).hasMessage("503 from payment provider");
            long ms = (System.nanoTime() - start) / 1_000_000;

            var gateway = ctx.getBean(com.example.properly.resilience.onelayer.PaymentGateway.class);
            printCalls(api.callTimes());
            System.out.println("=== retry at 1 layer: checkout attempts = " + checkout.attempts()
                    + ", gateway attempts = " + gateway.attempts() + ", provider calls = " + api.calls() + ", took " + ms + " ms");
            assertThat(api.calls()).isEqualTo(3);
        }
    }
}
