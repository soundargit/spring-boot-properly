package com.example.properly.resilience;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.properly.enable.ResilienceConfig;
import com.example.properly.resilience.inventory.InventoryApplication;
import com.example.properly.resilience.inventory.InventoryClient;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.junit.jupiter.api.Test;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ApplicationListener;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.resilience.retry.MethodRetryEvent;

/** Problem 1: @Retryable does nothing until something turns it on. */
class EnablingTest {

    private static ConfigurableApplicationContext start(Class<?>... sources) {
        return new SpringApplicationBuilder(sources).web(WebApplicationType.NONE).run();
    }

    @Test
    void withoutEnableResilientMethodsNothingRetries() {
        try (var ctx = start(InventoryApplication.class)) {
            InventoryClient client = ctx.getBean(InventoryClient.class);
            client.failNext(2);

            assertThatThrownBy(() -> client.stock("KETTLE"))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("inventory service unavailable");

            client.log().forEach(line -> System.out.println("=== " + line));
            System.out.println("=== no @EnableResilientMethods: bean class = " + client.getClass().getSimpleName()
                    + ", attempts = " + client.attempts());
            assertThat(client.attempts()).isEqualTo(1);
            assertThat(client.getClass()).isEqualTo(InventoryClient.class);   // not proxied at all
        }
    }

    @Test
    void withItTheDefaultsRetryThreeTimesOneSecondApart() {
        try (var ctx = start(InventoryApplication.class, ResilienceConfig.class)) {
            InventoryClient client = ctx.getBean(InventoryClient.class);
            client.failNext(2);

            long start = System.nanoTime();
            int stock = client.stock("KETTLE");
            long ms = (System.nanoTime() - start) / 1_000_000;

            client.log().forEach(line -> System.out.println("=== " + line));
            System.out.println("=== with @EnableResilientMethods: bean class = " + client.getClass().getSimpleName()
                    + ", stock = " + stock + ", attempts = " + client.attempts() + ", took " + ms + " ms");
            assertThat(stock).isEqualTo(12);
            assertThat(client.attempts()).isEqualTo(3);
            assertThat(ms).isBetween(1900L, 3000L);
        }
    }

    @Test
    void whenEveryAttemptFailsTheCallerGetsTheLastExceptionAfterFourAttempts() {
        try (var ctx = start(InventoryApplication.class, ResilienceConfig.class)) {
            List<MethodRetryEvent> events = new CopyOnWriteArrayList<>();
            ctx.addApplicationListener((ApplicationListener<MethodRetryEvent>) events::add);
            InventoryClient client = ctx.getBean(InventoryClient.class);
            client.failNext(100);

            long start = System.nanoTime();
            assertThatThrownBy(() -> client.stock("KETTLE"))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("inventory service unavailable");
            long ms = (System.nanoTime() - start) / 1_000_000;

            client.log().forEach(line -> System.out.println("=== " + line));
            System.out.println("=== always failing: attempts = " + client.attempts() + ", took " + ms + " ms, retry events = "
                    + events.size() + ", aborted flags = " + events.stream().map(MethodRetryEvent::isRetryAborted).toList()
                    + ", messages = " + events.stream().map(e -> e.getFailure().getMessage()).toList());
            assertThat(client.attempts()).isEqualTo(4);   // 1 call + maxRetries 3
            assertThat(ms).isBetween(2900L, 4000L);
            assertThat(events).hasSize(5);                 // one per failed attempt, plus one when retrying gives up
            assertThat(events.getLast().isRetryAborted()).isTrue();
        }
    }
}
