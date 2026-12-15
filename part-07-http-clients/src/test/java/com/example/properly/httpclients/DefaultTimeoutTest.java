package com.example.properly.httpclients;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;

/** With no timeout configured, a downstream that stops answering holds the calling thread. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class DefaultTimeoutTest {

    static StubServer stub;
    @Autowired RestClient.Builder bootBuilder;

    @BeforeAll static void start() throws Exception { stub = new StubServer(); }
    @AfterAll static void stop() { stub.close(); }

    @Test
    void bootPicksTheJdkClientWhenNothingElseIsOnTheClasspath() {
        String detected = ClientHttpRequestFactoryBuilder.detect().getClass().getSimpleName();
        System.out.println("=== detected request factory: " + detected);
        assertThat(detected).isEqualTo("JdkClientHttpRequestFactoryBuilder");
    }

    @SuppressWarnings("removal")
    @Test
    void restTemplateWaitsWithNoEnd() {
        var r = Waiting.after(Duration.ofSeconds(3), () -> new RestTemplate().getForObject(stub.url() + "/slow", String.class));
        System.out.println("=== new RestTemplate(): " + r);
        assertThat(r.stillWaiting()).isTrue();
    }

    @Test
    void restClientCreateWaitsWithNoEnd() {
        var r = Waiting.after(Duration.ofSeconds(3), () -> RestClient.create(stub.url()).get().uri("/slow").retrieve().body(String.class));
        System.out.println("=== RestClient.create(): " + r);
        assertThat(r.stillWaiting()).isTrue();
    }

    @Test
    void bootsBuilderWithoutPropertiesWaitsWithNoEnd() {
        var r = Waiting.after(Duration.ofSeconds(3), () -> bootBuilder.baseUrl(stub.url()).build().get().uri("/slow").retrieve().body(String.class));
        System.out.println("=== Boot's RestClient.Builder, no properties: " + r);
        assertThat(r.stillWaiting()).isTrue();
    }
}
