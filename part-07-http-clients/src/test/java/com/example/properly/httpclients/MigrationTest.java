package com.example.properly.httpclients;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;

@SuppressWarnings("removal")
class MigrationTest {

    static StubServer stub;

    @BeforeAll static void start() throws Exception { stub = new StubServer(); }
    @AfterAll static void stop() { stub.close(); }

    static class RatesUnavailableException extends RuntimeException { }

    @Test
    void restClientCreateFromARestTemplateKeepsItsInterceptors() {
        RestTemplate legacy = new RestTemplate();
        legacy.getInterceptors().add((req, body, exec) -> {
            req.getHeaders().add("X-Correlation-Id", "abc-123");
            return exec.execute(req, body);
        });

        String echoed = RestClient.create(legacy).get().uri(stub.url() + "/echo-header").retrieve().body(String.class);

        assertThat(echoed).isEqualTo("abc-123");
    }

    @Test
    void bothThrowTheSameExceptionForA503() {
        assertThatThrownBy(() -> new RestTemplate().getForObject(stub.url() + "/unavailable", String.class))
                .isInstanceOf(HttpServerErrorException.ServiceUnavailable.class);
        assertThatThrownBy(() -> RestClient.create(stub.url()).get().uri("/unavailable").retrieve().body(String.class))
                .isInstanceOf(HttpServerErrorException.ServiceUnavailable.class);
    }

    @Test
    void restClientCanMapAStatusToYourOwnException() {
        assertThatThrownBy(() -> RestClient.create(stub.url()).get().uri("/unavailable").retrieve()
                .onStatus(HttpStatusCode::is5xxServerError, (req, res) -> { throw new RatesUnavailableException(); })
                .body(String.class))
                .isInstanceOf(RatesUnavailableException.class);
    }
}
