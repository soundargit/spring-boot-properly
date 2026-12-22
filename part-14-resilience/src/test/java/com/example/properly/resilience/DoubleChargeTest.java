package com.example.properly.resilience;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

import com.example.properly.resilience.PaymentProvider.FirstRequest;
import com.example.properly.resilience.payments.CarefulPaymentClient;
import com.example.properly.resilience.payments.KeyedPaymentClient;
import com.example.properly.resilience.payments.PaymentClient;
import com.example.properly.resilience.payments.PaymentsApplication;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ApplicationListener;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.resilience.retry.MethodRetryEvent;
import org.springframework.web.client.ResourceAccessException;

/** Problem 2: a retried payment is a second payment. */
class DoubleChargeTest {

    private PaymentProvider provider;
    private ConfigurableApplicationContext ctx;
    private final Timeline timeline = new Timeline();

    @BeforeEach
    void start() throws Exception {
        provider = new PaymentProvider();
        ctx = new SpringApplicationBuilder(PaymentsApplication.class)
                .web(WebApplicationType.NONE)
                .properties("payments.url=" + provider.url(),
                            "spring.http.clients.read-timeout=1s")
                .run();
        provider.timeline(timeline);
        // every failed attempt, as @Retryable sees it
        ctx.addApplicationListener((ApplicationListener<MethodRetryEvent>) e -> timeline.add(
                e.isRetryAborted()
                        ? "client: @Retryable gives up and throws to the caller"
                        : "client: attempt failed: " + e.getFailure().getClass().getSimpleName()
                          + " (cause " + (e.getFailure().getCause() == null ? "none"
                                          : e.getFailure().getCause().getClass().getSimpleName()) + ")"));
    }

    @AfterEach
    void stop() {
        ctx.close();
        provider.close();
    }

    private void report(String label, Object result) {
        timeline.print();
        System.out.println("=== " + label + ": result = " + result + ", requests = " + provider.requests()
                + ", charges = " + provider.charges());
    }

    @Test
    void theDefaultRetryChargesTheCustomerTwice() {
        provider.firstRequest(FirstRequest.SLOW);

        timeline.add("client: charge(\"7\", 4999) called");
        String result = ctx.getBean(PaymentClient.class).charge("7", 4999);
        timeline.add("client: charge returned " + result);

        report("@Retryable, slow first answer", result);
        assertThat(result).isEqualTo("ch_2");
        assertThat(provider.requests()).isEqualTo(2);
        assertThat(provider.charges()).isEqualTo(2);
    }

    @Test
    void anIdempotencyKeyMakesTheRetrySafe() {
        provider.firstRequest(FirstRequest.SLOW);

        timeline.add("client: charge(\"7\", 4999) called");
        String result = ctx.getBean(KeyedPaymentClient.class).charge("7", 4999);
        timeline.add("client: charge returned " + result);

        report("@Retryable + Idempotency-Key", result);
        assertThat(result).isEqualTo("ch_1");
        assertThat(provider.requests()).isEqualTo(2);
        assertThat(provider.charges()).isEqualTo(1);
    }

    @Test
    void withoutKeysOnlyRetryWhatCertainlyWasNotCharged_timeout() {
        provider.firstRequest(FirstRequest.SLOW);

        timeline.add("client: charge(\"7\", 4999) called");
        Throwable thrown = catchThrowable(() -> ctx.getBean(CarefulPaymentClient.class).charge("7", 4999));
        timeline.add("client: charge threw " + thrown.getClass().getSimpleName());

        report("predicate, slow first answer", thrown.getClass().getSimpleName() + ": " + thrown.getMessage()
                + " (cause " + thrown.getCause().getClass().getName() + ")");
        assertThat(thrown).isInstanceOf(ResourceAccessException.class);
        assertThat(provider.requests()).isEqualTo(1);
        assertThat(provider.charges()).isEqualTo(1);
    }

    @Test
    void withoutKeysOnlyRetryWhatCertainlyWasNotCharged_503() {
        provider.firstRequest(FirstRequest.UNAVAILABLE);

        timeline.add("client: charge(\"7\", 4999) called");
        String result = ctx.getBean(CarefulPaymentClient.class).charge("7", 4999);
        timeline.add("client: charge returned " + result);

        report("predicate, 503 first", result);
        assertThat(result).isEqualTo("ch_1");
        assertThat(provider.requests()).isEqualTo(2);
        assertThat(provider.charges()).isEqualTo(1);
    }
}
