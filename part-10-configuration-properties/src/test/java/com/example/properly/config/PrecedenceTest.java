package com.example.properly.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.env.SystemEnvironmentPropertySource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;

/**
 * Problem 3: the value in application.properties isn't the one running.
 * The environment variable is simulated by replacing the system-environment property source,
 * which is where Spring reads real environment variables from.
 */
class PrecedenceTest {

    @Test
    void theFileWinsWhenNothingElseIsSet() {
        assertThat(timeout(Map.of())).isEqualTo(Duration.ofSeconds(5));
    }

    @Test
    void anEnvironmentVariableBeatsTheFile() {
        Duration t = timeout(Map.of("PAYMENTS_TIMEOUT", "30s"));
        System.out.println("=== PAYMENTS_TIMEOUT=30s, file says 5s: " + t);
        assertThat(t).isEqualTo(Duration.ofSeconds(30));
    }

    @Test
    void aCommandLineArgumentBeatsBoth() {
        Duration t = timeout(Map.of("PAYMENTS_TIMEOUT", "30s"), "--payments.timeout=10s");
        System.out.println("=== env 30s, file 5s, --payments.timeout=10s: " + t);
        assertThat(t).isEqualTo(Duration.ofSeconds(10));
    }

    /** The fix for "where did this value come from?": Actuator's env endpoint lists every source. */
    @Test
    void theEnvEndpointShowsEverySourceAndTheWinner() {
        try (ConfigurableApplicationContext ctx = app(Map.of("PAYMENTS_TIMEOUT", "30s"),
                "--server.port=0", "--management.endpoints.web.exposure.include=env",
                "--management.endpoint.env.show-values=always")) {
            String body = get(ctx, "/actuator/env/payments.timeout");
            System.out.println("=== /actuator/env/payments.timeout: " + body);
            assertThat(body).contains("\"property\":{\"source\":\"systemEnvironment\",\"value\":\"30s\"}")
                    .contains("System Environment Property \\\"PAYMENTS_TIMEOUT\\\"")
                    .contains("\"value\":\"5s\"");
        }
    }

    /** By default the endpoint hides values; the sources and origins are still there. */
    @Test
    void valuesAreMaskedUnlessYouAskForThem() {
        try (ConfigurableApplicationContext ctx = app(Map.of("PAYMENTS_TIMEOUT", "30s"),
                "--server.port=0", "--management.endpoints.web.exposure.include=env")) {
            String body = get(ctx, "/actuator/env/payments.timeout");
            System.out.println("=== masked: " + body);
            assertThat(body).contains("\"source\":\"systemEnvironment\"").contains("******")
                    .doesNotContain("30s");
        }
    }

    private static Duration timeout(Map<String, Object> env, String... args) {
        try (ConfigurableApplicationContext ctx = app(env, args("--spring.main.web-application-type=none", args))) {
            return ctx.getBean(PaymentProperties.class).timeout();
        }
    }

    private static ConfigurableApplicationContext app(Map<String, Object> env, String... args) {
        StandardEnvironment environment = new StandardEnvironment();
        environment.getPropertySources().replace(StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME,
                new SystemEnvironmentPropertySource(StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME, env));
        return new SpringApplicationBuilder(PaymentsApplication.class).environment(environment).run(args);
    }

    private static String get(ConfigurableApplicationContext ctx, String path) {
        String port = ctx.getEnvironment().getProperty("local.server.port");
        ResponseEntity<String> e = RestClient.create("http://localhost:" + port).get().uri(path)
                .retrieve().toEntity(String.class);
        return e.getBody();
    }

    private static String[] args(String first, String... rest) {
        String[] all = new String[rest.length + 1];
        all[0] = first;
        System.arraycopy(rest, 0, all, 1, rest.length);
        return all;
    }
}
