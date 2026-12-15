package com.example.properly.httpclients;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

/** The fix: one property, applied to every client built from Boot's builder. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE,
        properties = {"spring.http.clients.connect-timeout=1s", "spring.http.clients.read-timeout=1s"})
class ConfiguredTimeoutTest {

    static StubServer stub;
    @Autowired RestClient.Builder bootBuilder;

    @BeforeAll static void start() throws Exception { stub = new StubServer(); }
    @AfterAll static void stop() { stub.close(); }

    @Test
    void bootsBuilderNowGivesUpAfterTheReadTimeout() {
        var r = Waiting.after(Duration.ofSeconds(5), () -> bootBuilder.baseUrl(stub.url()).build().get().uri("/slow").retrieve().body(String.class));
        System.out.println("=== Boot's RestClient.Builder, read-timeout=1s: " + r);
        assertThat(r.stillWaiting()).isFalse();
        assertThat(r.failure()).isInstanceOf(ResourceAccessException.class);
        assertThat(r.took()).isBetween(Duration.ofMillis(900), Duration.ofSeconds(3));
    }

    @Test
    void aClientMadeWithCreateIgnoresTheProperty() {
        var r = Waiting.after(Duration.ofSeconds(3), () -> RestClient.create(stub.url()).get().uri("/slow").retrieve().body(String.class));
        System.out.println("=== RestClient.create() with the property set: " + r);
        assertThat(r.stillWaiting()).isTrue();
    }
}
