package com.example.properly.httpclients;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Duration;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.client.ResourceAccessException;

/** The interface client, configured by Boot from spring.http.serviceclient.rates.* */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class HttpServiceClientTest {

    static final StubServer stub = start();
    @Autowired RatesClient rates;

    static StubServer start() {
        try { return new StubServer(); } catch (Exception e) { throw new IllegalStateException(e); }
    }

    @DynamicPropertySource
    static void pointAtTheStub(DynamicPropertyRegistry registry) {
        registry.add("spring.http.serviceclient.rates.base-url", stub::url);
        registry.add("spring.http.serviceclient.rates.read-timeout", () -> "1s");
    }

    @AfterAll static void stop() { stub.close(); }

    @Test
    void theInterfaceCallsTheApi() {
        Rate gbp = rates.rate("GBP");
        System.out.println("=== RatesClient.rate(GBP): " + gbp);
        assertThat(gbp.rate()).isEqualByComparingTo(new BigDecimal("1.27"));
    }

    @Test
    void theGroupsReadTimeoutApplies() {
        var r = Waiting.after(Duration.ofSeconds(5), rates::slow);
        System.out.println("=== RatesClient.slow(), group read-timeout=1s: " + r);
        assertThat(r.stillWaiting()).isFalse();
        assertThat(r.failure()).isInstanceOf(ResourceAccessException.class);
    }
}
